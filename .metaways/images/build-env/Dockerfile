FROM ubuntu:24.04

RUN apt-get update
RUN apt-get install -y openjdk-21-jdk

ENV ANDROID_HOME=/opt/android-sdk
ENV GRADLE_OPTS="-Dorg.gradle.jvmargs=-Xmx8g -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8 -XX:+HeapDumpOnOutOfMemoryError -XX:+UseG1GC -Dkotlin.daemon.jvm.options=-Xmx4g"
ENV JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64

RUN apt-get install -y git wget curl zip

ARG CMDTOOLS_VERSION=14742923_latest
RUN mkdir -p $ANDROID_HOME \
 && wget https://dl.google.com/android/repository/commandlinetools-linux-${CMDTOOLS_VERSION}.zip \
 && unzip commandlinetools-linux-${CMDTOOLS_VERSION}.zip -d $ANDROID_HOME \
 && rm commandlinetools-linux-${CMDTOOLS_VERSION}.zip \
 && echo y | ${ANDROID_HOME}/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} --install "cmdline-tools;latest" \
 && printf 'y\ny\ny\ny\ny\ny\ny\ny\n\yn\yn\yn' | ${ANDROID_HOME}/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} --licenses

ENV BUILD_TOOLS_VERSION=34.0.0
RUN echo y | ${ANDROID_HOME}/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} --install "build-tools;${BUILD_TOOLS_VERSION}"

RUN chown -R 1000:1000 /opt/android-sdk
RUN wget https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar -O /usr/local/lib/bundletool.jar \
 && echo "alias bundletool='java -jar /usr/local/lib/bundletool.jar'" >> /home/ubuntu/.bashrc
