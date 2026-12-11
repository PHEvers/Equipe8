FROM postman/newman:6

WORKDIR /etc/newman

COPY gmud.postman_collection.json ./gmud.postman_collection.json
COPY config.sh ./config.sh.sh
COPY install_and_test_newman.sh ./install_and_test_newman.sh

ENTRYPOINT ["newman", "run", "gmud.postman_collection.json"]