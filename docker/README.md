# Docker Compose 서버 환경 설정 방법

Docker Compose로 간단하게 ArkBlock 서버와 웹 서버를 모두 로컬 환경에서 구성하는 방법입니다. 조금 설정을 변형하면, 충분히 프로덕션 환경에서도 사용 가능합니다.

## Docker 이미지 빌드

> 주의: 이전에 같은 Docker 이미지를 빌드한 적 있으면, `docker rmi` 등의 명령어로 이전 Docker 이미지를 지우는 것을 권장합니다.

1. 프로젝트 루트 폴더에서 다음 명령어를 실행합니다.

```sh
docker build -t arkblock/apiserver:0.1.0 ./
```

2. 다음 명령어로 경로를 변경하고, 빌드합니다.

```sh
cd apiserver/docker/ai-train
docker build -t arkblock/apiserver/ai-train:0.1.0 ./
```

3. 다음 명령어로 경로를 변경하고, 빌드합니다.

```sh
cd ../ai-optimize
docker build -t arkblock/apiserver/ai-optimize:0.1.0 ./
```

4. `cd` 명령어로 `web` 프로젝트로 이동한 후, 다음 명령어로 빌드합니다.

```sh
build -t "arkblock/web:0.1.0" ./
  --build-arg PUBLIC_APP_BASE=http://dev.bit41.net
  --build-arg PUBLIC_APP_API_BASE=http://apiserver.:8080
```

## Docker Compose로 서버 시작

1. 프로젝트 루트 경로에서 다음 명령어를 실행하여 경로 이동 후 필요한 서버들을 백그라운드에서 시작합니다.

```sh
cd docker
docker compose up -d
```

2. 만약 서버를 완전히 종료하고 싶으면, 아래 명령어를 같은 경로에서 사용하세요.

```sh
docker compose down
```

## 로컬 S3 호환 서버 초기 설정

AWS S3 API와 호환되는 오픈 소스 파일 서버를 대신 사용할 수 있습니다. 아래 단계를 거쳐 완료하면, `s3-data`와 같은 데이터 파일을 지우지 않는 한, 한 번만 설정하면 됩니다.

1. 파일 서버가 켜졌는지 아래 명령어로 확인합니다. 연결 문제가 없다면, 켜진 것입니다.

```sh
docker exec -it docker-s3-1 /garage status
```

2. 파일 서버 클러스터 레이아웃을 아래 명령어로 구성합니다. 로컬 환경이기 때문에 간단한 1 개의 노드 구성으로 설정합니다. 노드 ID는 이전 `status` 명령어로 확인 가능합니다. 원하면 최대 용량인 `5G`를 원하는대로 수정할 수 있습니다.

```sh
docker exec -it docker-s3-1 /garage layout assign -z bit41 -c 5G <노드 ID>
docker exec -it docker-s3-1 /garage layout apply --version 1
```

3. 이제 S3 API를 이용할 수 있습니다. 버킷과 키를 아래 명령어로 만듭니다. 키 ID와 Secret을 따로 잘 보관해야 합니다.

```sh
docker exec -it docker-s3-1 /garage bucket create arkblock-dataset
docker exec -it docker-s3-1 /garage key create arkblock-dataset-key
docker exec -it docker-s3-1 /garage bucket allow --read --write
  --owner arkblock-dataset --key arkblock-dataset-key
```

4. `compose.yaml` 파일에서 API 서버 환경 변수 중 `APP_S3_KEY`와 `APP_S3_SECRET`을 방금 잘 보관한 키와 비밀키로 대체합니다. 그다음 서버를 아래 명령얼로 재시작합니다.

```sh
docker compose down
docker compose up -d
```

5. 클라이언트가 파일 서버에 CORS 문제 없이 접근할 수 있도록 아래 명령어로 CORS 설정합니다. AWS CLI가 필요하며, 파일 서버 키와 비밀키로 로그인해야 합니다.

```sh
aws s3api put-bucket-cors --bucket arkblock-dataset
  --cors-configuration file://./arkblock-dataset-cors.json
```

## 웹사이트 접속

http://dev.bit41.net 웹사이트에 접속하여 접속되는지 그리고 API 관련 기능이 잘 작동하는지 확인하세요.
