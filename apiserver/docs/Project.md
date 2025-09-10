# 프로젝트 직렬화

블록 코딩 프로젝트 JSON 직렬화 문서입니다. 프로젝트 저장 및 불러오기, 코드 생성, 모델 불러오는 기능 등에 사용됩니다.

## 형식

기본적으로 JSON 형식입니다.

### 예시

```json5
{
  // 프로젝트 형식의 버전입니다.
  "version": 1,
  // 학습에 필요한 입력 파일입니다.
  "inputs": [
    {
      // 레이어의 고유 정수 아이디입니다.
      "id": 1,
      // 입력 데이터 종류입니다.
      "type": "custom",
      // 추가적인 입력 데이터 정보입니다.
      "options": {
        // 사용자 지정 데이터셋 고유 아이디입니다.
        "custom_id": "5305faff-3e54-4b0e-975f-a0d78f6b74c9"
      },
      // 이어진 다음 레이어 블록 아이디입니다.
      "next_ids": [
        2
      ],
      // 커스텀 데이터셋 이미지 차원 정보입니다.
      "image_size": [300, 200, 3]
    }
  ],
  // 학습 레이어 구성입니다.
  "layers": [
    {
      // 레이어의 고유 정수 아이디입니다.
      "id": 2,
      // 레이어 종류입니다.
      "type": "conv_2d",
      // 부가적인 레이어 설정값입니다.
      "options": {
        "filters": 32,
        "kernel_size": [
          3,
          3
        ],
        "activation": "relu"
      },
      // 이어진 다음 레이어 블록 아이디입니다.
      "next_ids": [
        3
      ]
    },
    {
      "id": 3,
      "type": "max_pooling_2d",
      "options": {
        "pool_size": [
          2,
          2
        ]
      },
      "next_ids": [
        4
      ]
    },
    {
      "id": 4,
      "type": "flatten",
      "options": {},
      "next_ids": [
        5
      ]
    },
    {
      "id": 5,
      "type": "dense",
      "options": {
        "units": 10,
        "activation": "softmax"
      },
      "next_ids": []
    }
  ],
  // 학습 모델 컴파일 인자입니다.
  "compile": {
    "optimizer": {
      "type": "adam",
      "learning_rate": 0.001
    },
    "loss": "sparse_categorical_crossentropy",
    "metrics": [
      "accuracy"
    ]
  },
  // 학습에 필요한 인자입니다.
  "fit": {
    "epochs": 10,
    "batch_size": 128
  },
  // 프로젝트 저장할 때만 사용하는 메타 데이터입니다.
  "metadata": {
    // 프로젝트 이름입니다.
    "name": "My Project 1",
    // 프로젝트 설명입니다.
    "description": "My random project!",
    // 현재 화면 위치 및 관련 정보입니다.
    "camera": {
      // 현재 화면 기준으로 어떤 좌표에 있는지 나타냅니다.
      "pos": [0.2, 100.3],
      // 화면 확대를 얼마나 했는지 나타냅니다.
      "zoom": 60.0,
    },
    // 블록들의 위치 정보입니다.
    "block_pos": [
      {
        "id": 1,
        "pos": [0.0, 10.2]
      },
      {
        "id": 2,
        "pos": [30.5, 20.7]
      },
      {
        "id": 3,
        "pos": [50.5, 30.6]
      },
      {
        "id": 4,
        "pos": [23.6, 54.3]
      },
      {
        "id": 5,
        "pos": [1.6, 67.1]
      }
    ],
    // 최적화된 블록 아이디를 나타냅니다.
    "optimized_blocks": [2, 3]
  }
}
```

|    키    |                                   값                                    |
|:-------:|:----------------------------------------------------------------------:|
| version | 프로젝트 형식의 버전입니다. 양의 정수입니다. 추후에 JSON 형식이 프로덕션 환경에서 변경되면, 형식 이전할 때 사용됩니다. |
| inputs  |                    학습에 필요한 입력 파일입니다. `Input` 형식입니다.                    |
| layers  |             학습 레이어 구성입니다. `Layer` 형식입니다. 배열 요소의 순서는 무시합니다.             |
| compile |                   학습 모델 컴파일 인자입니다. `Compile` 형식입니다.                    |
|   fit   |                      학습에 필요한 인자입니다. `Fit` 형식입니다.                       |

### Input

학습 입력 데이터입니다.

|     키      |                                 값                                  |
|:----------:|:------------------------------------------------------------------:|
|     id     |             레이어의 고유 정수 아이디입니다. 한 프로젝트 내에서는 중복될 수 없습니다.             |
|    type    |               입력 데이터 종류입니다. `InputType`에 한정된 문자열입니다.               |
|  options   |                         추가적인 입력 데이터 정보입니다.                         |
|  next_ids  | 이어진 다음 레이어 블록 아이디입니다. 정수가 포함된 배열입니다. 현재 프로젝트 내 블록 아이디만 포함할 수 있습니다. |
| image_size |    커스텀 데이터셋 이미지 차원 정보입니다. width, height, channel 정수가 포함된 배열입니다.    |

#### InputType (입력 데이터 종류)

- `mnist`
- `cifar10`
- `cifar100`
- `fashion_mnist`
- `california_housing`
- `custom`: 사용자가 직접 업로드한 학습 데이터입니다. `options`의 `custom_id`에 데이터셋 고유 아이디를 포함해야 합니다.

### Layer (레이어 종류)

학습 레이어입니다.

|    키     |                                                  값                                                   |
|:--------:|:----------------------------------------------------------------------------------------------------:|
|    id    |                          레이어의 고유 정수 아이디입니다. 정수입니다. 한 프로젝트 내에서는 중복될 수 없습니다.                           |
|   type   |                                              레이어 종류입니다.                                              |
| options  |                    부가적인 레이어 설정값입니다. 레이어 종류에 따라 값이 없을 수 있습니다. `LayerOption` 형식입니다.                    |
| next_ids | 이어진 다음 레이어 블록 아이디입니다. 정수가 포함된 배열입니다. 현재 프로젝트 내 블록 아이디만 포함할 수 있습니다. 만약 배열이 비어 있으면, 마지막 출력 블록으로 설정됩니다. |

### LayerOption

학습에 사용할 수 있는 레이어 종류 및 세부 설정입니다.

특정 설정값은 기본적으로 클라이언트에서 설정하지 않습니다. 설정하지 않으면 값으로 `null`을 설정하거나, 아예 키와 값을 설정하지 않고 생략할 수도 있습니다. 코드 생성기는 적절한 설정값을 구하여 학습 코드를 생성해야 합니다.

#### dense

|    설정 키    |                     설정 값                     |
|:----------:|:--------------------------------------------:|
|   units    |           양의 정수입니다. 출력 공간을 지정합니다.            |
| activation | 활성 함수 종류입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다. |

#### einsum_dense

|     설정 키     |                       설정 값                       |
|:------------:|:------------------------------------------------:|
|   equation   |               Einsum을 설명하는 방정식입니다.               |
| output_shape | 출력 공간을 지정합니다. 문자열 `none`을 사용하여 입력 크기에 맞출 수 있습니다. |
|  activation  |   활성 함수 종류입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.   |

#### activation

|    설정 키    |     설정 값     |
|:----------:|:------------:|
| activation | 활성 함수 종류입니다. |

#### embedding

|    설정 키    |             설정 값              |
|:----------:|:-----------------------------:|
| input_dim  |   vocabulary 크기입니다. 정수입니다.    |
| output_dim | Dense Embedding 차원입니다. 정수입니다. |

#### masking

|    설정 키    |       설정 값       |
|:----------:|:----------------:|
| mask_value | 마스크 값입니다. 실수입니다. |

#### identity

설정값이 따로 없습니다. 식별용이라서 기능도 없는 레이어입니다.

#### conv_1d

|     설정 키      |                     설정 값                     |
|:-------------:|:--------------------------------------------:|
|    filters    |             출력 공간을 지정합니다. 정수입니다.             |
|  kernel_size  | 합성곱층의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 1개의 정수입니다. |
|    strides    |           정수 또는 배열 형식의 1개의 정수입니다.            |
|    padding    |    `valid` 또는 `same` 또는 `causal` 문자열입니다.     |
|  data_format  | `channels_last` 또는 `channels_first` 문자열입니다.  |
| dilation_rate |           정수 또는 배열 형식의 1개의 정수입니다.            |
|    groups     |                  양의 정수입니다.                   |
|  activation   |  활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.   |
|   use_bias    |           불형입니다. Bias를 추가할지 나타냅니다.           |

#### conv_2d

|     설정 키      |                     설정 값                     |
|:-------------:|:--------------------------------------------:|
|    filters    |             출력 공간을 지정합니다. 정수입니다.             |
|  kernel_size  | 합성곱층의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 2개의 정수입니다. |
|    strides    |           정수 또는 배열 형식의 2개의 정수입니다.            |
|    padding    |          `valid` 또는 `same` 문자열입니다.           |
|  data_format  | `channels_last` 또는 `channels_first` 문자열입니다.  |
| dilation_rate |           정수 또는 배열 형식의 2개의 정수입니다.            |
|    groups     |                  양의 정수입니다.                   |
|  activation   |  활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.   |
|   use_bias    |           불형입니다. Bias를 추가할지 나타냅니다.           |

#### conv_3d

|     설정 키      |                     설정 값                     |
|:-------------:|:--------------------------------------------:|
|    filters    |             출력 공간을 지정합니다. 정수입니다.             |
|  kernel_size  | 합성곱층의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 3개의 정수입니다. |
|    strides    |           정수 또는 배열 형식의 3개의 정수입니다.            |
|    padding    |          `valid` 또는 `same` 문자열입니다.           |
|  data_format  | `channels_last` 또는 `channels_first` 문자열입니다.  |
| dilation_rate |           정수 또는 배열 형식의 3개의 정수입니다.            |
|    groups     |                  양의 정수입니다.                   |
|  activation   |  활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.   |
|   use_bias    |           불형입니다. Bias를 추가할지 나타냅니다.           |

#### separable_conv_1d

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|     filters      |                 출력 공간을 지정합니다. 정수입니다.                  |
|   kernel_size    | depthwise 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 1개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 1개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 1개의 정수입니다.                |
| depth_multiplier |              입력당 출력 채널 개수입니다. 양의 정수입니다.               |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### separable_conv_2d

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|     filters      |                 출력 공간을 지정합니다. 정수입니다.                  |
|   kernel_size    | depthwise 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 2개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 2개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 2개의 정수입니다.                |
| depth_multiplier |              입력당 출력 채널 개수입니다. 양의 정수입니다.               |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### depthwise_conv_1d

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|   kernel_size    | depthwise 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 1개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 1개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
| depth_multiplier |              입력당 출력 채널 개수입니다. 양의 정수입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 1개의 정수입니다.                |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### depthwise_conv_2d

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|   kernel_size    | depthwise 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 2개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 2개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
| depth_multiplier |              입력당 출력 채널 개수입니다. 양의 정수입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 2개의 정수입니다.                |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### conv_1d_transpose

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|     filters      |                 출력 공간의 차원입니다. 정수입니다.                  |
|   kernel_size    | transpose 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 1개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 1개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 1개의 정수입니다.                |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### conv_2d_transpose

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|     filters      |                 출력 공간의 차원입니다. 정수입니다.                  |
|   kernel_size    | transpose 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 2개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 2개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 2개의 정수입니다.                |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### conv_3d_transpose

|       설정 키       |                         설정 값                          |
|:----------------:|:-----------------------------------------------------:|
|     filters      |                 출력 공간의 차원입니다. 정수입니다.                  |
|   kernel_size    | transpose 합성곱의 윈도우 크기를 지정합니다. 정수 또는 배열 형식의 3개의 정수입니다. |
|     strides      |                정수 또는 배열 형식의 3개의 정수입니다.                |
|     padding      |               `valid` 또는 `same` 문자열입니다.               |
|   data_format    |      `channels_last` 또는 `channels_first` 문자열입니다.      |
|  dilation_rate   |                정수 또는 배열 형식의 3개의 정수입니다.                |
|    activation    |       활성 함수입니다. 문자열 `none`이면, 활성 함수를 적용하지 않습니다.       |
|     use_bias     |               불형입니다. Bias를 추가할지 나타냅니다.                |

#### max_pooling_1d

|    설정 키     |                                              설정 값                                              |
|:-----------:|:----------------------------------------------------------------------------------------------:|
|  pool_size  |                               Max Pooling 윈도우 크기를 지정합니다. 정수입니다.                                |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                   `valid` 또는 `same` 문자열입니다.                                    |
| data_format |                          `channels_last` 또는 `channels_first` 문자열입니다.                           |

#### max_pooling_2d

|    설정 키     |                                                       설정 값                                                       |
|:-----------:|:----------------------------------------------------------------------------------------------------------------:|
|  pool_size  |                                             정수 또는 2개의 정수가 포함된 배열입니다.                                             |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 2개의 정수가 포함된 배열 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                            `valid` 또는 `same` 문자열입니다.                                             |
| data_format |                                   `channels_last` 또는 `channels_first` 문자열입니다.                                    |

#### max_pooling_3d

|    설정 키     |                                                       설정 값                                                       |
|:-----------:|:----------------------------------------------------------------------------------------------------------------:|
|  pool_size  |                                             정수 또는 3개의 정수가 포함된 배열입니다.                                             |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 3개의 정수가 포함된 배열 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                            `valid` 또는 `same` 문자열입니다.                                             |
| data_format |                                   `channels_last` 또는 `channels_first` 문자열입니다.                                    |

#### average_pooling_1d

|    설정 키     |                                              설정 값                                              |
|:-----------:|:----------------------------------------------------------------------------------------------:|
|  pool_size  |                             Average Pooling 윈도우 크기를 지정합니다. 정수입니다.                              |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                   `valid` 또는 `same` 문자열입니다.                                    |
| data_format |                          `channels_last` 또는 `channels_first` 문자열입니다.                           |

#### average_pooling_2d

|    설정 키     |                                              설정 값                                              |
|:-----------:|:----------------------------------------------------------------------------------------------:|
|  pool_size  |                                    정수 또는 2개의 정수가 포함된 배열입니다.                                    |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                   `valid` 또는 `same` 문자열입니다.                                    |
| data_format |                          `channels_last` 또는 `channels_first` 문자열입니다.                           |

#### average_pooling_3d

|    설정 키     |                                              설정 값                                              |
|:-----------:|:----------------------------------------------------------------------------------------------:|
|  pool_size  |                                    정수 또는 3개의 정수가 포함된 배열입니다.                                    |
|   strides   | 각각의 Pooling 마다 얼마나 움직일 건지 지정합니다. 정수 또는 `none` 문자열입니다. `none` 문자열이면, `pool_size`와 같은 크기로 지정됩니다. |
|   padding   |                                   `valid` 또는 `same` 문자열입니다.                                    |
| data_format |                          `channels_last` 또는 `channels_first` 문자열입니다.                           |

#### global_max_pooling_1d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### global_max_pooling_2d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### global_max_pooling_3d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### global_average_pooling_1d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### global_average_pooling_2d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### global_average_pooling_3d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |
|  keepdims   |                   불형입니다.                    |

#### batch_normalization

|       설정 키        |                          설정 값                           |
|:-----------------:|:-------------------------------------------------------:|
|       axis        |                정규화되어야 할 축을 정합니다. 정수입니다.                 |
|     momentum      |                  이동 평균의 모멘텀입니다. 실수입니다.                  |
|      epsilon      |     0으로 나누는 것을 피하기 위해 분산에 작은 부동 소수점을 추가합니다. 실수입니다.      |
|      center       | `true`이면 정규화된 텐서에 베타의 오프셋을 추가합니다. `true` 또는 `false`입니다. |
|       scale       |        `true`이면 감마를 곱합니다. `true` 또는 `false`입니다.         |
| beta_initializer  |                     베타 가중치를 초기화합니다.                     |
| gamma_initializer |                   감마 가중치에 대한 초기화합니다.                    |

#### dropout

| 설정 키 |                설정 값                |
|:----:|:----------------------------------:|
| rate | Drop할 입력 유닛 비율입니다. 0과 1 사이의 실수입니다. |
| seed |         무작위 시드입니다. 정수입니다.          |

#### reshape

|     설정 키     |                     설정 값                      |
|:------------:|:---------------------------------------------:|
| target_shape | 변환할 모양입니다. 배치는 차원으로 고려하지 않습니다. 정수로 구성된 배열입니다. |

#### flatten

설정값이 따로 없습니다.

#### repeat_vector

| 설정 키 |            설정 값            |
|:----:|:--------------------------:|
|  n   | 입력을 몇 번 반복할지 지정합니다. 정수입니다. |

#### permute

| 설정 키 |                           설정 값                            |
|:----:|:---------------------------------------------------------:|
| dims | 주어진 패턴에 따라 차원을 정렬합니다. 배치는 차원으로 고려하지 않습니다. 1 이상의 정수 배열입니다. |

#### cropping_1d

|   설정 키   |           설정 값           |
|:--------:|:------------------------:|
| cropping | 정수 또는 2개의 정수가 포함된 배열입니다. |

#### cropping_2d

|    설정 키     |                         설정 값                         |
|:-----------:|:----------------------------------------------------:|
|  cropping   | 정수 또는 2개의 정수가 포함된 배열 또는 정수 2개가 포함된 배열을 2개 포함한 배열입니다. |
| data_format |     `channels_last` 또는 `channels_first` 문자열입니다.      |

#### cropping_3d

|    설정 키     |                         설정 값                         |
|:-----------:|:----------------------------------------------------:|
|  cropping   | 정수 또는 3개의 정수가 포함된 배열 또는 정수 2개가 포함된 배열을 3개 포함한 배열입니다. |
| data_format |     `channels_last` 또는 `channels_first` 문자열입니다.      |

#### up_sampling_1d

| 설정 키 |  설정 값  |
|:----:|:------:|
| size | 정수입니다. |

#### up_sampling_2d

|     설정 키      |                                 설정 값                                  |
|:-------------:|:---------------------------------------------------------------------:|
|     size      |                       정수 또는 2개의 정수가 포함된 배열입니다.                        |
|  data_format  |              `channels_last` 또는 `channels_first` 문자열입니다.              |
| interpolation | 문자열 `bicubic`, `bilinear`, `lanczos3`, `lanczos5`, `nearest` 중 하나입니다. |

#### up_sampling_3d

|     설정 키      |                                 설정 값                                  |
|:-------------:|:---------------------------------------------------------------------:|
|     size      |                       정수 또는 3개의 정수가 포함된 배열입니다.                        |
|  data_format  |              `channels_last` 또는 `channels_first` 문자열입니다.              |

#### zero_padding_1d

|    설정 키     |                    설정 값                     |
|:-----------:|:-------------------------------------------:|
|   padding   |          정수 또는 2개의 정수가 포함된 배열입니다.           |
| data_format | `channels_last` 또는 `channels_first` 문자열입니다. |

#### zero_padding_2d

|    설정 키     |                         설정 값                         |
|:-----------:|:----------------------------------------------------:|
|   padding   | 정수 또는 2개의 정수가 포함된 배열 또는 정수 2개가 포함된 배열을 2개 포함한 배열입니다. |
| data_format |     `channels_last` 또는 `channels_first` 문자열입니다.      |

#### zero_padding_3d

|    설정 키     |                         설정 값                         |
|:-----------:|:----------------------------------------------------:|
|   padding   | 정수 또는 3개의 정수가 포함된 배열 또는 정수 2개가 포함된 배열을 3개 포함한 배열입니다. |
| data_format |     `channels_last` 또는 `channels_first` 문자열입니다.      |

#### lstm

|         설정 키          |                                                                    설정 값                                                                    |
|:---------------------:|:------------------------------------------------------------------------------------------------------------------------------------------:|
|         units         |                                                          출력 공간의 차원입니다. 양의 정수입니다.                                                           |
|      activation       |                                    사용할 활성화 함수입니다. 기본적으로 `tanh`입니다. `none` 문자열을 사용하면, 활성 함수가 적용되지 않습니다.                                     |
| recurrent_activation  |                               재귀 단계에 사용할 활성화 함수입니다. 기본적으로 `sigmoid`입니다. `none` 문자열을 사용하면, 활성 함수가 적용되지 않습니다.                                |
|       use_bias        |                                    레이어가 바이어스 벡터를 사용해야 하는지 여부입니다. `true` 또는 `false`입니다. 기본값은 `true`입니다.                                     |
|  kernel_initializer   |                                      입력의 선형 변환에 사용되는 커널 가중치 행렬의 초기화 방식입니다. 기본값은 `glorot_uniform`입니다.                                       |
| recurrent_initializer |                                     순환 상태의 선형 변환에 사용되는 순환 커널 가중치 행렬의 초기화 방식입니다. 기본값은 `orthogonal`입니다.                                      |
|   bias_initializer    |                                                    바이어스 벡터의 초기화 방식입니다. 기본값은 `zeros`입니다.                                                    |
|   unit_forget_bias    |             `true`이면 초기화 시 망각 게이트의 바이어스에 1을 더합니다. 또한, `bias_initializer` `0`이 강제로 적용됩니다. `true` 또는 `false`입니다. 기본값은 `true`입니다.             |
|  kernel_regularizer   |                                              `kernel` 가중치 행렬에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                               |
| recurrent_regularizer |                                         `recurrent_kernel` 가중치 행렬에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                          |
|   bias_regularizer    |                                                  바이어스 벡터에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                                   |
| activity_regularizer  |                                              레이어 출력(활성화 함수)에 적용되는 정규화 함수입니다. 기본값은 `none`입니다.                                               |
|   kernel_constraint   |                                               `kernel` 가중치 행렬에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                               |
| recurrent_constraint  |                                          `recurrent_kernel` 가중치 행렬에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                          |
|    bias_constraint    |                                                   바이어스 벡터에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                                   |
|        dropout        |                                       입력에 대한 선형 변환 단계에서 드롭아웃 비율입니다. `0`과 `1` 사이의 실수입니다. 기본값은 `0`입니다.                                       |
|   recurrent_dropout   |                                     순환 상태에 대한 선형 변환 단계에서 드롭아웃 비율입니다. `0`과 `1` 사이의 실수입니다. 기본값은 `0`입니다.                                      |
|         seed          |                                                    드롭아웃 시드로 사용되는 정수입니다. 기본값은 `none`입니다.                                                    |
|   return_sequences    | 시퀀스 전체 출력(각 타임스텝별 출력)을 반환할지 여부입니다. `true`이면 (batch, timesteps, units) 형태로, `false`이면 마지막 출력만 반환합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다. |
|     return_state      |                               	마지막 은닉 상태와 캐리 상태를 출력에 추가로 반환할지 여부입니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                                |
|     go_backwards      |                 입력 시퀀스를 역순으로 처리할지 여부입니다. `true`이면 입력 시퀀스를 역순으로 처리하여 역순 시퀀스를 반환합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                  |
|       stateful        |                 배치 간에 상태를 유지할지 여부입니다. `true`이면 이전 배치의 마지막 상태를 다음 배치의 초기 상태로 사용합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                  |
|        unroll         |                순환 unroll 여부입니다. `true`이면 계산 그래프가 언롤되어 성능이 향상될 수 있으나, 메모리 사용량이 증가합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                |

#### simple_rnn

|         설정 키          |                                                                    설정 값                                                                    |
|:---------------------:|:------------------------------------------------------------------------------------------------------------------------------------------:|
|         units         |                                                          출력 공간의 차원입니다. 양의 정수입니다.                                                           |
|      activation       |                                    사용할 활성화 함수입니다. 기본적으로 `tanh`입니다. `none` 문자열을 사용하면, 활성 함수가 적용되지 않습니다.                                     |
|       use_bias        |                                    레이어가 바이어스 벡터를 사용해야 하는지 여부입니다. `true` 또는 `false`입니다. 기본값은 `true`입니다.                                     |
|  kernel_initializer   |                                      입력의 선형 변환에 사용되는 커널 가중치 행렬의 초기화 방식입니다. 기본값은 `glorot_uniform`입니다.                                       |
| recurrent_initializer |                                     순환 상태의 선형 변환에 사용되는 순환 커널 가중치 행렬의 초기화 방식입니다. 기본값은 `orthogonal`입니다.                                      |
|   bias_initializer    |                                                    바이어스 벡터의 초기화 방식입니다. 기본값은 `zeros`입니다.                                                    |
|  kernel_regularizer   |                                              `kernel` 가중치 행렬에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                               |
| recurrent_regularizer |                                         `recurrent_kernel` 가중치 행렬에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                          |
|   bias_regularizer    |                                                  바이어스 벡터에 적용할 정규화 함수입니다. 기본값은 `none`입니다.                                                   |
| activity_regularizer  |                                              레이어 출력(활성화 함수)에 적용되는 정규화 함수입니다. 기본값은 `none`입니다.                                               |
|   kernel_constraint   |                                               `kernel` 가중치 행렬에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                               |
| recurrent_constraint  |                                          `recurrent_kernel` 가중치 행렬에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                          |
|    bias_constraint    |                                                   바이어스 벡터에 적용할 제약 함수입니다. 기본값은 `none`입니다.                                                   |
|        dropout        |                                       입력에 대한 선형 변환 단계에서 드롭아웃 비율입니다. `0`과 `1` 사이의 실수입니다. 기본값은 `0`입니다.                                       |
|   recurrent_dropout   |                                     순환 상태에 대한 선형 변환 단계에서 드롭아웃 비율입니다. `0`과 `1` 사이의 실수입니다. 기본값은 `0`입니다.                                      |
|   return_sequences    | 시퀀스 전체 출력(각 타임스텝별 출력)을 반환할지 여부입니다. `true`이면 (batch, timesteps, units) 형태로, `false`이면 마지막 출력만 반환합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다. |
|     return_state      |                               	마지막 은닉 상태와 캐리 상태를 출력에 추가로 반환할지 여부입니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                                |
|     go_backwards      |                 입력 시퀀스를 역순으로 처리할지 여부입니다. `true`이면 입력 시퀀스를 역순으로 처리하여 역순 시퀀스를 반환합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                  |
|       stateful        |                 배치 간에 상태를 유지할지 여부입니다. `true`이면 이전 배치의 마지막 상태를 다음 배치의 초기 상태로 사용합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                  |
|        unroll         |                순환 unroll 여부입니다. `true`이면 계산 그래프가 언롤되어 성능이 향상될 수 있으나, 메모리 사용량이 증가합니다. `true` 또는 `false`입니다. 기본값은 `false`입니다.                |

#### 활성 함수 종류

- `celu`
- `elu`
- `exponential`
- `gelu`
- `glu`
- `hard_shrink`
- `hard_sigmoid`
- `hard_silu`
- `hard_tanh`
- `leaky_relu`
- `linear`
- `log_sigmoid`
- `log_softmax`
- `mish`
- `relu`
- `relu6`
- `selu`
- `sigmoid`
- `silu`
- `softmax`
- `soft_shrink`
- `softplus`
- `softsign`
- `sparse_plus`
- `sparsemax`
- `squareplus`
- `tanh`
- `tanh_shrink`
- `threshold`

### Compile

학습 모델 컴파일 인자입니다.

|     키     |                      값                      |
|:---------:|:-------------------------------------------:|
| optimizer |    최적화 관련 설정입니다. Optimizer 타입을 참고해 주세요.     |
|   loss    |       손실 함수입니다. Loss 종류에 한정된 문자열입니다.        |
|  metrics  | 평가 함수입니다. Metrics 종류에 한정된 문자열 요소가 있는 배열입니다. |

#### Optimizer

최적화 관련 설정입니다.

|       키       |             값             |
|:-------------:|:-------------------------:|
|   optimizer   | Optimizer 종류에 한정된 문자열입니다. |
| learning_rate |     학습률입니다. 양의 실수입니다.     |

##### Optimizer 종류

- `sgd`
- `rmsprop`
- `adam`
- `adamw`
- `adadelta`
- `adagrad`
- `adamax`
- `adafactor`
- `nadam`
- `ftrl`
- `lion`
- `lamb`
- `lossscaleoptimizer`
- `muon`

#### Loss 종류

- `binary_crossentropy`
- `categorical_crossentropy`
- `sparse_categorical_crossentropy`
- `mean_squared_error`
- `mean_absolute_error`
- `huber_loss`
- `poisson`
- `logcosh`

#### Metrics 종류

- `accurancy`

### Fit

학습에 필요한 인자입니다.

|     키      |          값          |
|:----------:|:-------------------:|
|   epochs   | 에포크 수입니다. 양의 정수입니다. |
| batch_size | 배치 크기입니다. 양의 정수입니다. |

### Metadata

프로젝트 저장할 때만 사용하는 메타 데이터입니다. 그외의 상황에서는 사용하거나 포함해서는 안 됩니다.

카메라 및 블록 좌표는 절대적인 기준이 필요하며, 확대했다고 좌표가 달라지거나, 다른 프로젝트와 좌표 기준이 다른 상황이 발생해서는 안 됩니다.

|        키         |                                     값                                      |
|:----------------:|:--------------------------------------------------------------------------:|
|       name       |                        프로젝트 이름입니다. 최대 50자의 문자열입니다.                         |
|   description    |                        프로젝트 설명입니다. 최대 500자 문자열입니다.                         |
|      camera      |                     현재 화면 위치 및 관련 정보입니다. 모델 저장시 제외합니다.                     |
|    camera.pos    |            현재 화면 기준으로 어떤 좌표에 있는지 나타냅니다. 실수 X, Y 좌표로 구성된 배열입니다.             |
|   camera.zoom    |                      화면 확대를 얼마나 했는지 나타냅니다. 양의 실수입니다.                       |
|    block_pos     | 블록들의 위치 정보입니다. `inputs`와 `layers` 블록의 좌표를 지정합니다. `MetadataBlockPos` 형식입니다. |
| optimized_blocks |                     최적화된 블록 아이디를 나타냅니다. 블록 아이디 리스트입니다.                     |

#### MetadataBlockPos

|  키  |                       값                       |
|:---:|:---------------------------------------------:|
| id  | `inputs` 또는 `layers`에 있는 블록 고유 아이디입니다. 정수입니다. |
| pos |     해당 블록의 위치입니다. 실수 X, Y 좌표로 구성된 배열입니다.      |
