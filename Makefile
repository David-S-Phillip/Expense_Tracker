IMAGE_NAME = expense-tracker
CONTAINER_NAME = expense-tracker-app
PORT = 5050

.PHONY: build docker-build run stop clean

build:
	mvn clean package -DskipTests

docker-build: build
	docker build -t $(IMAGE_NAME) .

run: docker-build
	docker rm -f $(CONTAINER_NAME) 2>/dev/null || true
	docker run -d --name $(CONTAINER_NAME) -p $(PORT):$(PORT) $(IMAGE_NAME)

stop:
	docker stop $(CONTAINER_NAME)

clean:
	rm -rf target
	docker rmi -f $(IMAGE_NAME) 2>/dev/null || true

test:
	mvn clean test

compile:
	mvn clean compile

package:
	mvn clean package

