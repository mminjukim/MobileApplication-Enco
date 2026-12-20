# Enco

> **2026-2학기 모바일응용 기말 프로젝트**

## 애플리케이션 개요

인디/재즈 밴드의 공연을 관람 후 후기를 기록하는 애플리케이션

<img src="./docs/images/mockup.png" width="500" alt="목업">

## 핵심 기능

- 공연 일시, 공연 제목, 감상평 등을 작성
- Spotify API를 활용해 어떤 아티스트의 공연이었는지 등록
- Spotify API를 활용해 기억에 남았던 셋리스트 곡 등록
- 후기 사진 (대표 사진) 촬영 또는 갤러리에서 등록
- 방문한 공연장의 위치를 지도에 표시

## 디렉터리 구조

```text
app/
├── src/main/
│   ├── java/ddwu/com/mobile/enco/
│   │   ├── MainActivity.kt       
│   │   ├── EncoApplication.kt    
│   │   ├── data/                # 데이터 저장과 접근 처리
│   │   │   ├── entity/           
│   │   │   ├── repository/      
│   │   │   ├── datasource/      
│   │   │   ├── EncoDatabase.kt  
│   │   │   └── RecordDao.kt     
│   │   ├── network/             # Retrofit 설정, API 정의, 응답과 오류 모델
│   │   └── ui/                  # Composable 화면과 ViewModel
│   │       ├── navigation/      # NavHost와 화면 이동 및 ViewModel 공유 설정
│   │       ├── main/            # 기록 목록 화면
│   │       ├── addrecord/       # 등록 및 수정, 아티스트와 곡 검색
│   │       ├── detail/          # 기록 상세 화면
│   │       ├── map/             # 방문한 공연장의 지도 보기
│   │       ├── components/      # 버튼, 검색창, 지도 등 공통 UI
│   │       └── theme/           
│   ├── res/                     
│   └── AndroidManifest.xml      
└── build.gradle.kts             
```