# Nangor Blast - Makefile
# Membungkus Gradle wrapper supaya perintahnya seragam untuk semua anggota.

GRADLE := ./gradlew
ifeq ($(OS),Windows_NT)
	GRADLE := gradlew.bat
endif

.PHONY: all build run test jar clean

all: build

build:
	$(GRADLE) build -x test

run:
	$(GRADLE) run --console=plain -q

gui:
	$(GRADLE) run --console=plain -q --args="--gui"

test:
	$(GRADLE) test

jar:
	$(GRADLE) fatJar
	@echo "Jalankan dengan: java -jar build/libs/nangor-blast-all.jar"

clean:
	$(GRADLE) clean
