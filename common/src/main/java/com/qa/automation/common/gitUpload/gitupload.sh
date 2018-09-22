#!/bin/bash

# You can pass below argument values from the code
reportName=$1;
folderPath=$2;

repoURL=https://chchandurao@bitbucket.org/chchandurao/filesrepository.git;
uploaderBranch=master;

projectName=$(echo $repoURL | sed -e 's,.*:\(.*/\)\?,,' -e 's/\.git$//');
echo Cloning Project : ${projectName}

echo Cleaning workspace..
if [ -d ${projectName} ]; then
  rm -f -r ${projectName}
fi

git clone $repoURL;
echo Repository cloned : ${repoURL}

echo Setting up git directory and work tree location
git --git-dir=$projectName/.git --work-tree=$projectName checkout -b $uploaderBranch;

backUpFolderCount=$(ls -d ./filesrepository/Run-*/ | wc -l)
echo Number of backup folders found : ${backUpFolderCount}

nextNum=`expr $backUpFolderCount + 1`;
echo New backup folder name : "Run-"$nextNum;

echo Creating folder structure with backup folder name : "Run-"$nextNum;
mkdir ./$projectName/"Run-"$nextNum;

echo Copying reports into folder structure
touch ./$projectName/"Run-"$nextNum/file01
touch ./$projectName/"Run-"$nextNum/file02

git --git-dir=$projectName/.git --work-tree=$projectName add .;
git --git-dir=$projectName/.git --work-tree=$projectName commit -m "Result upload from Jenkins";
git --git-dir=$projectName/.git --work-tree=$projectName push origin -u $uploaderBranch;