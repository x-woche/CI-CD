## Ignore SSL Certificate
GIT_SSL_NO_VERIFY=true

## login auf openshift
oc login -n=ex-woche-test -u=kubeadmin --server=https://api.test.vkb.local:6443

## docker build image
docker build -t server:aubergine .

## docker run image
docker run -d --name server -p 8080:8080 server:aubergine

## docker list container
docker container ls -a

## docker stop container
docker container stop server

## docker remove container
docker container rm server

## Pipeline erstellen/ändern
oc apply -f pipelineYAML

## Task hinzufügen
oc apply -f taskYAML

## Workspace erstellen
oc apply -f workspaceYAML

## pipelineRun hinzufügen
oc apply -f pipelineRunYAML