build/mw-image-build-env: .metaways/images/build-env/Dockerfile
	docker build -f .metaways/images/build-env/Dockerfile -t local/element-x-build-env .
	mkdir -p build/
	echo local/element-x-build-env > build/mw-image-build-env

.PHONY: assemble build cli sign test

test: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash -c "./gradlew testDebugUnitTest"

bundle: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash -c "./gradlew bundleGplayRelease"

sign: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash -c "/opt/android-sdk/build-tools/34.0.0/apksigner sign -v --ks .metaways/release.keystore -ks-pass pass:$$(sops -d .metaways/keystorepassword.sops.txt) -ks-key-alias riot.im --min-sdk-version 24 --in app/build/outputs/bundle/gplayRelease/app-gplay-release.aab --out app/build/outputs/app-gplay-release-signed.aab"

build: setVersion bundle sign

cli: build/mw-image-build-env
	docker run -it -v $$(pwd):/app -v ~/.gradle-docker:/home/ubuntu/.gradle --user $$(id -u) --workdir /app $$(cat build/mw-image-build-env) bash
