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

## Task - MavenFileExample:
apiVersion: tekton.dev/v1beta1
kind: Task
metadata:
  name: maven-build
spec:
  resources:
    inputs:
    - name: workspace-git
      targetPath: /
      type: git
  steps:
  - name: build
    image: maven:3.6.0-jdk-8-slim
    command:
    - /usr/bin/mvn
    args:
    - install
	
## example Task Creation (yaml to apply)
	apiVersion: tekton.dev/v1
	kind: Task
	metadata:
		name: hello-world-task
		namespace: my-project
	spec:
		steps:
		  - name: print-message
			image: registry.access.redhat.com/ubi8/ubi-minimal
			script: |
				#!/bin/sh
				echo "Hello from Tekton on OpenShift!"
				

	apiVersion: tekton.dev/v1
	kind: Task
	metadata
		name: test
	spec:
		steps:
		  - name: serverTask
			image: server:Artischocke