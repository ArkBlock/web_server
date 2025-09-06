# Bit41 API Server

비트 고급 41기 1조 프로젝트의 주요 API 서버입니다.

## 문서

- [API 문서](docs/API.md): 프론트엔드 ⇄ API 서버 통신입니다.
- [내부적인 API 문서](docs/Internal.md): API 서버 ⇄ AI Train Container 내부적인 통신 API 문서입니다.
- [프로젝트 직렬화 문서](docs/Project.md): 블록 코딩 프로젝트 JSON 직렬화 문서입니다. 프로젝트 저장 및 불러오기, 코드 생성 등에 사용됩니다.

## 빌드

빌드하려면, 먼저 `.env` 파일을 만들어서 `DEPLOY_TOKEN` 환경 변수를 설정해야 합니다. 비공개 Maven 레지스트리에 접근하기 때문입니다.

예시

```env
CODEGENRATOR_DEPLOY_TOKEN=ExampleToken1234
BLOCKINTELLISENSE_DEPLOY_TOKEN=ExampleToken5678
```

## 구조도

![Diagram](./docs/Diagram.png)

## ERD

![ERD](./docs/ERD.png)

## 실행

기본적으로 Docker 이미지로 배포되어 있기 때문에, 일반적인 Docker 실행 방식으로 실행할 수 있습니다.

### 볼륨 바인딩

Docker Daemon에 직접적으로 연결하여 수행하는 기능 및 유닉스 도메인 소켓을 호스트 서버와 공유하고 있기 때문에, 아래 주소를 볼륨 바인딩 작업해야 합니다.

- `/var/run/docker.sock`: Docker Daemon에 접근하기 위한 소켓 경로입니다.
- `/tmp/arkblock-apiserver/`: API 서버에서 만든 컨테이너와 UNIX 소켓으로 통신하기 위한 공유 디렉터리입니다.
- `/app/run/`: API 서버와 학습 및 최적화 서버 임시 파일 공유를 위한 경로입니다.
