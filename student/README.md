# Student App

## JAX-RS Examples

Class `StudentResource`

Discussions:

For examples use commit `507c92b19fd3c8d4ced4de32d7bbf831b973988b`

- MediaType, URL Design, HTTP Header (Accept)
  `#getStudentFlexible`, `#getStudentAsCsv`, `#getStudentAsJson`

  ```shell
  curl http://localhost:8080/students/234?format=csv
  curl http://localhost:8080/students/234?format=json
  curl -H "Accept: text/csv" http://localhost:8080/students/234
  curl -H "Accept: application/json" http://localhost:8080/students/234

  ```

  ```

  ```

- Response Handling  
  Object vs. Response  
  Managing lists (`#getAllStudents`)

  ```shell
  curl http://localhost:8080/students
  ```

  How to manage meta information (e.g. https://jsonapi.org/)

- Bean Validation  
  `#addStudent`
