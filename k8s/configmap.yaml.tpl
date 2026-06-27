apiVersion: v1
kind: ConfigMap

metadata:
  name: execution-service-config

data:
  APP_ENV: "k8s"
  SPRING_PROFILES_ACTIVE: "prod"

  SPRING_DATA_MONGODB_HOST: "${MONGO_ENDPOINT}"
  SPRING_DATA_MONGODB_PORT: "27017"
  SPRING_DATA_MONGODB_DATABASE: "oficina48"
  SPRING_DATA_MONGODB_USERNAME: "oficina48"

  SQS_ENDPOINT: "${SQS_ENDPOINT}"