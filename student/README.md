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

## AWS Lambda (JVM)

- Extension `quarkus-amazon-lambda-http` in `pom.xml` → `mvn package` creates `target/function.zip`
- Locally: `mvn quarkus:dev` (HTTP on 8080); `java -jar` opens no HTTP port (Lambda runtime only)
- IAM role with `AWSLambdaBasicExecutionRole`, then:

  ```shell
  aws lambda create-function --function-name student --runtime java25 \
    --handler io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest \
    --role <role-arn> --zip-file fileb://target/function.zip --memory-size 512 --timeout 15
  aws lambda create-function-url-config --function-name student --auth-type NONE
  aws lambda update-function-code --function-name student --zip-file fileb://target/function.zip
  ```

- Public Function URL instead of API Gateway (also needs `add-permission` for public access)
- Runtime `java25` – the generated `sam.jvm.yaml` says `java21`, which fails for Java 25 bytecode
- Cold start ~3 s (init ~1.6 s + first request ~1 s), warm ~150 ms → SnapStart or native build
