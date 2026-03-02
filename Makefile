build/mw-image-build-env: .metaways/images/build-env/Dockerfile
	docker build -f .metaways/images/build-env/Dockerfile -t local/element-x-build-env .
	mkdir -p build/
	echo local/element-x-build-env > build/mw-image-build-env

.PHONY: assemble cli

assemble: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash -c "./gradlew :app:assembleGplayDebug"

cli: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash