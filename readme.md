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

create secret generic git-auth --from-literal=username=os4 --from-literal=password=Haus1234
secret/git-auth created
PS C:\Users\User\Documents\CI_CD_Chain_ExWocheDez25\simple-server> oc secrets link builder git-auth
PS C:\Users\User\Documents\CI_CD_Chain_ExWocheDez25\simple-server> ​​oc secrets link pipeline git-auth --for=mount
PS C:\Users\User\Documents\CI_CD_Chain_ExWocheDez25\simple-server> oc secrets link pipeline git-auth --for=pull