FROM maven:3.9.7-eclipse-temurin-21

RUN apt-get update && \
    apt-get install -y curl && \
    curl -fsSL https://deb.nodesource.com/setup_16.x | bash - && \
    apt-get install -y nodejs

COPY backend-api-automation/pom.xml /code/framework/pom.xml

COPY backend-api-automation/src /code/framework/src
COPY backend-api-automation/logs /code/framework/logs
#COPY backend-api-automation/allure-results /code/framework/allure-results
COPY backend-api-automation/reports /code/framework/reports
COPY backend-api-automation/testData /code/framework/testData
COPY backend-api-automation/.env /code/framework/.env
COPY backend-api-automation/node_modules /code/framework/node_modules
COPY backend-api-automation/main.js /code/framework/main.js
COPY backend-api-automation/package.json /code/framework/package.json
COPY backend-api-automation/package-lock.json /code/framework/package-lock.json
COPY backend-api-automation/testrail.xml /code/framework/testrail.xml
COPY backend-api-automation/test_kyc_service.xml /code/framework/test_kyc_service.xml
COPY backend-api-automation/test_topup_service.xml /code/framework/test_topup_service.xml
COPY backend-api-automation/test_user_management_service.xml /code/framework/test_user_management_service.xml
COPY backend-api-automation/test_master.xml /code/framework/test_master.xml
COPY backend-api-automation/test_banking_service.xml /code/framework/test_banking_service.xml

WORKDIR /code/framework
RUN mvn dependency:resolve

# # Use environment variables for the Maven profile, country, and environment
# ENV MAVEN_PROFILE=master
# ENV COUNTRY=gh
# ENV ENVIRONMENT=stg

# Print the variables for debugging
ENTRYPOINT ["sh", "-c", "echo MAVEN_PROFILE=${MAVEN_PROFILE} && echo COUNTRY=${COUNTRY} && echo ENVIRONMENT=${ENVIRONMENT} && mvn test -P${MAVEN_PROFILE} -Dcountry=${COUNTRY} -Denvironment=${ENVIRONMENT} -Dloanlevel=${LOANLEVEL} -Dinfluxdb.cloud.url=${INFLUXDB_CLOUD_URL:-https://us-east-1-1.aws.cloud2.influxdata.com} -Dinfluxdb.cloud.token=${INFLUXDB_CLOUD_TOKEN} -Dinfluxdb.cloud.org=${INFLUXDB_CLOUD_ORG:-wrib} -DBUILD_ID=${BUILD_ID:-local} -DBRANCH_NAME=${BRANCH_NAME:-unknown} -Dtest.profile=${TEST_PROFILE:-master}"]