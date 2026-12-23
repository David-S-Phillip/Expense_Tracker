IMAGE_NAME = expense-tracker
CONTAINER_NAME = expense-tracker-app
PORT = 5050

.PHONY: build docker-build run stop clean test compile package

# Builds the portable FAT .jar file
# currently creating the JAR even if tests fail we skip them
build:
	mvn clean package -DskipTests

# Builds the docker image
docker-build: build
	docker build -t $(IMAGE_NAME) .

# Removes any containers with the same name
# Creates the local data folder and mounts it to /app/data so SQLite persists
# Runs the docker container on the port, names it, and passes the image name
run: docker-build
	mkdir -p data
	docker rm -f $(CONTAINER_NAME) 2>/dev/null || true
	docker run -d --name $(CONTAINER_NAME) -p $(PORT):$(PORT) -v $(PWD)/data:/app/data $(IMAGE_NAME)

# Stops the docker container from running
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