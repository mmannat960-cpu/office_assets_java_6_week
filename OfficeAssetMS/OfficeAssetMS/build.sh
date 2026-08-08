#!/bin/bash
set -e
mkdir -p out
find src -name '*.java' > sources.txt
javac -d out @sources.txt
echo 'Main-Class: com.assetms.Main' > manifest.txt
jar cfm OfficeAssetMS.jar manifest.txt -C out .
rm -f sources.txt manifest.txt
echo 'Build complete: OfficeAssetMS.jar'
