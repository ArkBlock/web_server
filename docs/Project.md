# 프로젝트 직렬화

블록 코딩 프로젝트 JSON 직렬화 문서입니다. 프로젝트 저장 및 불러오기, 코드 생성 등에 사용됩니다.

## 형식

기본적으로 JSON 형식입니다.

### 예시

```json5
{
  // 프로젝트 형식의 버전입니다. 추후에 JSON 형식이 프로덕션 환경에서 변경되면, 형식 이전할 때 사용됩니다.
  "version": 1,
  // 학습에 필요한 입력 파일입니다.
  "inputs": [
    {
      // 서버에 미리 업로드한 입력 파일의 고유 아이디입니다.
      "id": 1
    }
  ],
  // 학습 레이어 구성입니다.
  "layers": [
    {
      // 레이어의 고유 아이디입니다. 한 프로젝트 내에서는 중복될 수 없습니다.
      "id": 1,
      // 레이어 종류입니다.
      "type": "conv2D",
      // 부가적인 레이어 설정값입니다. 레이어 종류에 따라 없을 수 있습니다.
      // 특정 설정값은 기본적으로 클라이언트에서 설정하지 않습니다. 설정하지 않으면 값으로 null을 제공합니다.
      // 코드 생성기는 적절한 설정값을 구하여 학습 코드를 생성해야 합니다.
      "options": {
        "filters": 32,
        "kernel_size": [
          3,
          3
        ],
        "activation": "relu"
      }
    },
    {
      "id": 2,
      "type": "maxPooling2D",
      "options": {
        "pool_size": [
          2,
          2
        ]
      }
    },
    {
      "id": 3,
      "type": "flatten",
      "options": {}
    },
    {
      "id": 4,
      "type": "dense",
      "options": {
        "units": 10,
        "activation": "softmax"
      }
    }
  ],
  // 학습 모델 컴파일 인자입니다.
  "compile": {
    "optimizer": "adam",
    "loss": "sparse_categorical_crossentropy",
    "metrics": [
      "accuracy"
    ]
  },
  // 학습에 필요한 인자입니다.
  "fit": {
    "epochs": 10,
    "batch_size": 128
  }
}
```

### 레이어 종류

학습에 사용할 수 있는 레이어 종류 및 세부 설정입니다.

#### Dense

|    설정 키    |          설정 값           |
|:----------:|:-----------------------:|
|   units    | 양의 정수입니다. 출력 공간을 지정합니다. |
| activation |      활성 함수 종류입니다.       |
