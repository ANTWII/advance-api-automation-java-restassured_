# Set default values for environment variables if they are not provided
PROFILE=${PROFILE:-master}
COUNTRY=${COUNTRY:-ghana}
ENVIRONMENT=${ENVIRONMENT:-stg}

# Run the Docker container with the specified environment variables and volume mounts
docker run -e MAVEN_PROFILE=${PROFILE} \
           -e COUNTRY=${COUNTRY} \
           -e ENVIRONMENT=${ENVIRONMENT} \
           -v $(pwd)/test_master.xml:/code/framework/test_master.xml \
           -v $(pwd)/test_banking_service.xml:/code/framework/test_banking_service.xml \
           -v $(pwd)/test_user_management_service.xml:/code/framework/test_user_management_service.xml \
           -v $(pwd)/test_topup_service.xml:/code/framework/test_topup_service.xml \
           -v $(pwd)/test_kyc_service.xml:/code/framework/test_kyc_service.xml \
           -v $(pwd)/testrail.xml:/code/framework/testrail.xml \
           -v $(pwd)/src:/code/framework/src \
           -v $(pwd)/logs:/code/framework/logs \
           -v $(pwd)/allure-results:/code/framework/allure-results \
           -v $(pwd)/reports:/code/framework/reports \
           -v $(pwd)/testData:/code/framework/testData \
           -v $(pwd)/.env:/code/framework/.env \
           mywrib:v3
