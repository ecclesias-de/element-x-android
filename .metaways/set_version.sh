#!/bin/env bash
tag=$(git describe --tags)
tagWithoutV=${tag/#v/}
versionYear=$(echo $tag | cut -d "." -f1 | cut -d "v" -f2)
versionMonth=$(echo $tag | cut -d "." -f2)
versionMonthNoLeadingZero=${versionMonth/#0/}
versionReleaseNumber=$(echo $tag | cut -d "." -f3 | cut -d "-" -f1)
ecclesiasPatchVersion=$(echo $tag | cut -d "." -f3 | cut -d "-" -f2 | awk -Frc '{print $1}' | cut -c11-)
ecclesiasReleaseCandidateVersion=$(echo $tag | cut -d "." -f3 | cut -d "-" -f2 | awk -Frc '{print $2}')

echo $versionYear.$versionMonth.$versionReleaseNumber-ecclesias$ecclesiasPatchVersion $ecclesiasReleaseCandidateVersion

versionsFile=plugins/src/main/kotlin/Versions.kt
cp $versionsFile $versionsFile.original

versionsFileHash=$(sha256sum $versionsFile)

sed -i "s/private const val versionYear = .*/private const val versionYear = ${versionYear}/" ${versionsFile}
sed -i "s/private const val versionMonth = .*/private const val versionMonth = ${versionMonthNoLeadingZero}/" ${versionsFile}
sed -i "s/private const val versionReleaseNumber = .*/private const val versionReleaseNumber = ${versionReleaseNumber}/" ${versionsFile}

if [[ "$versionsFileHash" != "$(sha256sum $versionsFile)" ]]; then
  echo "WARNING: versions file update, tag may not match elements release version"
fi

sed -i "s/private const val ecclesiasPatchVersion = .*/private const val ecclesiasPatchVersion = ${ecclesiasPatchVersion}/" ${versionsFile}
sed -i "s/private const val ecclesiasReleaseCandidateVersion = .*/private const val ecclesiasReleaseCandidateVersion = ${ecclesiasReleaseCandidateVersion:=0}/" ${versionsFile}
sed -i "s/private const val tag = .*/private const val tag = \"${tagWithoutV}\"/" ${versionsFile}


