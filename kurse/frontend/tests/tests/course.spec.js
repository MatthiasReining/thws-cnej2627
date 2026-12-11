// @ts-check
/**
 * System tests for the course BC of kurse/frontend.
 * One describe per requirement group Rn, one test per statement Rn.m —
 * the id leads the test title and traces to app/src/course/package-info.md.
 * Each test creates its own courses with a unique Kürzel through the backend
 * and deletes them afterwards.
 */
const { test, expect } = require('@playwright/test');

const API = 'http://localhost:8080';

/** Kürzel of the courses the running test created — deleted after each test. */
let created = [];

const uniqueCode = () => {
  const code = `PW${Math.floor(Math.random() * 1_000_000)}`;
  created.push(code);
  return code;
};

test.afterEach(async ({ request }) => {
  await Promise.all(created.map(code => request.delete(`${API}/courses/${code}`)));
  created = [];
});

/** @param {import('@playwright/test').APIRequestContext} request */
const createCourse = async (request, course) => {
  const response = await request.post(`${API}/courses`, { data: course });
  expect(response.status(), await response.text()).toBe(201);
  return course.code;
};

const fwpm = (request, capacity = 3) =>
  createCourse(request, { code: uniqueCode(), title: 'Cloud Native Enterprise Java', type: 'FWPM', capacity });

const mainSubject = request =>
  createCourse(request, { code: uniqueCode(), title: 'Webentwicklung', type: 'HAUPTFACH' });

const enroll = async (request, code, matriculationNumber, name) => {
  const response = await request.post(`${API}/courses/${code}/participants`, { data: { matriculationNumber, name } });
  expect(response.status(), await response.text()).toBe(201);
};

/**
 * Opens a view the way a user reaches it: start page, then client-side navigation.
 * @param {import('@playwright/test').Page} page
 * @param {string} path
 */
const open = async (page, path) => {
  await page.goto('/');
  if (path !== '/') {
    await page.evaluate(target => navigation.navigate(target).finished, path);
  }
};

/** @param {import('@playwright/test').Page} page */
const courseLink = (page, code) => page.getByRole('link', { name: code, exact: true });

/** The value of a key figure, e.g. figure(page, 'Kapazität'). */
const figure = (page, label) =>
  page.locator('.stats > div').filter({ has: page.locator('dt', { hasText: new RegExp(`^${label}$`) }) }).locator('dd');

const participantItems = page => page.getByRole('region', { name: 'Teilnehmer' }).getByRole('listitem');

const invalid = locator => locator.evaluate(input => !(/** @type {HTMLInputElement} */ (input)).validity.valid);

test.describe('R1: Kursliste anzeigen', () => {

  test('R1.1 — zeigt jeden Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl', async ({ page, request }) => {
    const code = await fwpm(request, 25);
    await enroll(request, code, '1234567', 'Duke');
    await open(page, '/');
    const row = page.getByRole('row').filter({ has: courseLink(page, code) });
    await expect(row.getByRole('cell')).toHaveText([code, 'Cloud Native Enterprise Java', 'FWPM', /^1\s\/\s25\s*$/]);
  });

  test('R1.2 — zeigt „Keine Kurse vorhanden“, wenn kein Kurs existiert', async ({ page }) => {
    await page.route(`${API}/courses`, route => route.fulfill({ json: [] }));
    await open(page, '/');
    await expect(page.getByText('Keine Kurse vorhanden')).toBeVisible();
  });

  test('R1.3 — zeigt eine Fehlermeldung, wenn das Backend nicht erreichbar ist', async ({ page }) => {
    await page.route(`${API}/courses`, route => route.abort());
    await open(page, '/');
    await expect(page.getByRole('alert')).toHaveText('Das Backend ist nicht erreichbar.');
  });
});

test.describe('R2: Kursliste filtern', () => {
  let fwpmCode;
  let mainSubjectCode;

  test.beforeEach(async ({ page, request }) => {
    fwpmCode = await fwpm(request);
    mainSubjectCode = await mainSubject(request);
    await open(page, '/');
    await expect(courseLink(page, fwpmCode)).toBeVisible();
  });

  test('R2.1 — Filter „FWPM“ zeigt nur FWPM', async ({ page }) => {
    await page.getByRole('radio', { name: 'FWPM' }).check();
    await expect(courseLink(page, fwpmCode)).toBeVisible();
    await expect(courseLink(page, mainSubjectCode)).toHaveCount(0);
  });

  test('R2.2 — Filter „Hauptfach“ zeigt nur Hauptfächer', async ({ page }) => {
    await page.getByRole('radio', { name: 'Hauptfach' }).check();
    await expect(courseLink(page, mainSubjectCode)).toBeVisible();
    await expect(courseLink(page, fwpmCode)).toHaveCount(0);
  });

  test('R2.3 — Filter „Alle“ zeigt jeden Kurs', async ({ page }) => {
    await page.getByRole('radio', { name: 'FWPM' }).check();
    await page.getByRole('radio', { name: 'Alle' }).check();
    await expect(courseLink(page, fwpmCode)).toBeVisible();
    await expect(courseLink(page, mainSubjectCode)).toBeVisible();
  });
});

test.describe('R3: Kurs anlegen', () => {

  test.beforeEach(async ({ page }) => {
    await open(page, '/add');
  });

  test('R3.1 — gültige Angaben zeigen die Detailansicht des neuen Kurses', async ({ page }) => {
    const code = uniqueCode();
    await page.getByRole('radio', { name: /^FWPM/ }).check();
    await page.getByLabel('Kürzel').fill(code);
    await page.getByLabel('Titel').fill('Quarkus in der Cloud');
    await page.getByLabel('Kapazität').fill('20');
    await page.getByRole('button', { name: 'Kurs anlegen' }).click();
    await expect(page).toHaveURL(`/courses/${code}`);
    await expect(page.getByRole('heading', { name: 'Quarkus in der Cloud' })).toBeVisible();
  });

  test('R3.2 — eine ungültige Angabe verhindert das Absenden', async ({ page }) => {
    await page.getByLabel('Kürzel').fill('cnej-2');
    await page.getByLabel('Titel').fill('Quarkus');
    await page.getByLabel('Kapazität').fill('20');
    await page.getByRole('button', { name: 'Kurs anlegen' }).click();
    await expect(page).toHaveURL('/add');
    expect(await invalid(page.getByLabel('Kürzel'))).toBe(true);
  });

  test('R3.3 — beim Typ Hauptfach gibt es kein Feld für die Kapazität', async ({ page }) => {
    await expect(page.getByLabel('Kapazität')).toBeVisible();
    await page.getByRole('radio', { name: /^Hauptfach/ }).check();
    await expect(page.getByLabel('Kapazität')).toHaveCount(0);
  });

  test('R3.4 — eine Ablehnung des Backends erscheint als Meldung', async ({ page, request }) => {
    const code = await mainSubject(request);
    await page.getByRole('radio', { name: /^Hauptfach/ }).check();
    await page.getByLabel('Kürzel').fill(code);
    await page.getByLabel('Titel').fill('Duplikat');
    await page.getByRole('button', { name: 'Kurs anlegen' }).click();
    await expect(page.getByRole('alert')).toContainText('existiert bereits');
  });

  test('R3.5 — nach einer Ablehnung bleiben die Eingaben erhalten', async ({ page, request }) => {
    const code = await mainSubject(request);
    await page.getByRole('radio', { name: /^Hauptfach/ }).check();
    await page.getByLabel('Kürzel').fill(code);
    await page.getByLabel('Titel').fill('Duplikat');
    await page.getByRole('button', { name: 'Kurs anlegen' }).click();
    await expect(page.getByRole('alert')).not.toBeEmpty();
    await expect(page.getByLabel('Kürzel')).toHaveValue(code);
    await expect(page.getByLabel('Titel')).toHaveValue('Duplikat');
  });
});

test.describe('R4: Kurs anzeigen', () => {
  let code;

  test.beforeEach(async ({ page, request }) => {
    code = await fwpm(request, 3);
    await enroll(request, code, '1234567', 'Duke');
    await enroll(request, code, '2345678', 'Tux');
    await open(page, '/');
    await courseLink(page, code).click();
  });

  test('R4.1 — zeigt Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl', async ({ page }) => {
    await expect(page.getByRole('heading', { name: 'Cloud Native Enterprise Java' })).toBeVisible();
    await expect(page.locator('.course-eyebrow')).toHaveText(`${code}FWPM`);
    await expect(figure(page, 'Kapazität')).toHaveText('3');
    await expect(figure(page, 'Teilnehmer')).toHaveText('2');
  });

  test('R4.2 — zeigt jeden Teilnehmer mit Matrikelnummer und Name', async ({ page }) => {
    const items = participantItems(page);
    await expect(items).toHaveCount(2);
    await expect(items.nth(0)).toContainText('Duke');
    await expect(items.nth(0)).toContainText('1234567');
    await expect(items.nth(1)).toContainText('Tux');
    await expect(items.nth(1)).toContainText('2345678');
  });

  test('R4.3 — ein unbekanntes Kürzel zeigt die Meldung des Backends', async ({ page }) => {
    await open(page, '/courses/NOPE0');
    await expect(page.getByRole('alert')).toContainText('keinen Kurs');
  });
});

test.describe('R5: Kurs ändern', () => {
  let code;

  test.beforeEach(async ({ page, request }) => {
    code = await fwpm(request, 3);
    await enroll(request, code, '1234567', 'Duke');
    await enroll(request, code, '2345678', 'Tux');
    await open(page, `/courses/${code}`);
  });

  test('R5.1 — gespeicherte Werte erscheinen in der Detailansicht', async ({ page }) => {
    await page.getByLabel('Titel').fill('Cloud Native Java');
    await page.getByLabel('Kapazität').fill('5');
    await page.getByRole('button', { name: 'Speichern' }).click();
    await expect(page.getByRole('heading', { name: 'Cloud Native Java' })).toBeVisible();
    await expect(figure(page, 'Kapazität')).toHaveText('5');
    await expect(figure(page, 'Freie Plätze')).toHaveText('3');
  });

  test('R5.2 — eine Ablehnung des Backends erscheint als Meldung', async ({ page }) => {
    await page.getByLabel('Kapazität').fill('1');
    await page.getByRole('button', { name: 'Speichern' }).click();
    await expect(page.getByRole('alert')).toContainText('kleiner als die Teilnehmerzahl');
    await expect(page.getByLabel('Kapazität')).toHaveValue('1');
  });
});

test.describe('R6: Kurs löschen', () => {
  let code;

  test.beforeEach(async ({ page, request }) => {
    code = await fwpm(request, 3);
    await enroll(request, code, '1234567', 'Duke');
    await open(page, `/courses/${code}`);
    await page.getByRole('button', { name: 'Kurs löschen' }).click();
  });

  test('R6.1 — Löschen zeigt einen Dialog zur Bestätigung', async ({ page }) => {
    const dialog = page.getByRole('dialog', { name: `Kurs ${code} löschen?` });
    await expect(dialog).toBeVisible();
    await expect(dialog).toContainText('mit 1 Teilnehmer entfernt');
  });

  test('R6.2 — Bestätigen zeigt die Kursliste ohne den Kurs', async ({ page, request }) => {
    await page.getByRole('dialog').getByRole('button', { name: 'Löschen', exact: true }).click();
    await expect(page).toHaveURL('/');
    await expect(page.getByRole('heading', { name: 'Kursliste' })).toBeVisible();
    await expect(courseLink(page, code)).toHaveCount(0);
    expect((await request.get(`${API}/courses/${code}`)).status()).toBe(404);
  });

  test('R6.3 — Abbrechen behält den Kurs', async ({ page, request }) => {
    await page.getByRole('dialog').getByRole('button', { name: 'Abbrechen' }).click();
    await expect(page.getByRole('dialog')).toBeHidden();
    await expect(page).toHaveURL(`/courses/${code}`);
    expect((await request.get(`${API}/courses/${code}`)).status()).toBe(200);
  });
});

test.describe('R7: Student einschreiben', () => {

  test('R7.1 — der eingeschriebene Student erscheint in der Teilnehmerliste', async ({ page, request }) => {
    const code = await mainSubject(request);
    await open(page, `/courses/${code}`);
    await page.getByLabel('Matrikelnummer').fill('1111111');
    await page.getByLabel('Name').fill('Ada');
    await page.getByRole('button', { name: 'Einschreiben' }).click();
    await expect(participantItems(page)).toHaveCount(1);
    await expect(participantItems(page).first()).toContainText('Ada');
    await expect(figure(page, 'Teilnehmer')).toHaveText('1');
  });

  test('R7.2 — eine Matrikelnummer ohne genau 7 Ziffern verhindert das Absenden', async ({ page, request }) => {
    const code = await mainSubject(request);
    await open(page, `/courses/${code}`);
    await page.getByLabel('Matrikelnummer').fill('123');
    await page.getByLabel('Name').fill('Ada');
    await page.getByRole('button', { name: 'Einschreiben' }).click();
    expect(await invalid(page.getByLabel('Matrikelnummer'))).toBe(true);
    await expect(page.getByText('Keine Teilnehmer')).toBeVisible();
  });

  test('R7.3 — eine Ablehnung des Backends erscheint als Meldung', async ({ page, request }) => {
    const code = await fwpm(request, 1);
    await enroll(request, code, '1234567', 'Duke');
    await open(page, `/courses/${code}`);
    await page.getByLabel('Matrikelnummer').fill('2345678');
    await page.getByLabel('Name').fill('Tux');
    await page.getByRole('button', { name: 'Einschreiben' }).click();
    await expect(page.getByRole('alert')).toContainText('Kapazität von 1 erreicht');
  });
});

test.describe('R8: Student austragen', () => {

  test('R8.1 — Austragen entfernt den Teilnehmer ohne Rückfrage', async ({ page, request }) => {
    const code = await mainSubject(request);
    await enroll(request, code, '1234567', 'Duke');
    await open(page, `/courses/${code}`);
    await expect(participantItems(page)).toHaveCount(1);
    await page.getByRole('button', { name: 'Duke austragen' }).click();
    await expect(participantItems(page)).toHaveCount(0);
    await expect(page.getByRole('dialog')).toHaveCount(0);
    await expect(page.getByText('Keine Teilnehmer')).toBeVisible();
  });
});
