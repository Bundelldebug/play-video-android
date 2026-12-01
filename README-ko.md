<div align="center">

<img src="docs/images/icon.png" width="96" alt="플레이 아이콘">

# 플레이 (Play)

**리퀴드 글래스 시네마 스타일 Android 로컬 · 네트워크 스트림 동영상 플레이어**

Java · Android 8.0+ · AGSL Liquid Glass · 자막 · NPU 오디오/업스케일러

[![최신 버전](https://img.shields.io/github/v/release/Bundelldebug/play-video-android?label=%EC%B5%9C%EC%8B%A0%20%EB%B2%84%EC%A0%84)](https://github.com/Bundelldebug/play-video-android/releases/latest)
[![다운로드 수](https://img.shields.io/github/downloads/Bundelldebug/play-video-android/total?label=%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C)](https://github.com/Bundelldebug/play-video-android/releases)
[![라이선스](https://img.shields.io/github/license/Bundelldebug/play-video-android?label=%EB%9D%BC%EC%9D%B4%EC%84%A0%EC%8A%A4)](LICENSE)

[**APK 다운로드**](https://github.com/Bundelldebug/play-video-android/releases/latest) · [모든 릴리스](https://github.com/Bundelldebug/play-video-android/releases) · [English](README.md)

<table>
<tr>
<td width="33%"><img src="docs/images/phone-home-light.png" alt="플레이 홈 라이트"></td>
<td width="33%"><img src="docs/images/phone-home-dark.png" alt="플레이 홈 다크"></td>
<td width="33%"><img src="docs/images/phone-player.png" alt="플레이어 오버레이"></td>
</tr>
<tr>
<td align="center">시네마 홈 (라이트)</td>
<td align="center">시네마 홈 (다크)</td>
<td align="center">글래스 재생 화면</td>
</tr>
</table>

</div>

> 위 이미지는 Robolectric UI 테스트(`PlayUiTest`)에서 샘플 영상(`인터스텔라 4K UHD`, `제주도 드론 브이로그`)으로 렌더링한 화면입니다. 실기기 하드웨어 디코딩 및 위젯 배치는 아직 확인하지 못했습니다.

## 차례

[주요 기능](#주요-기능) · [홈 화면 위젯](#홈-화면-위젯) · [설치](#설치) · [개인정보와 네트워크](#개인정보와-네트워크) · [알려진 제한](#알려진-제한) · [빌드](#빌드)

## 주요 기능

### 시네마 홈 · 폴더 · 라이브러리

<table>
<tr>
<td width="33%"><img src="docs/images/phone-folders.png" alt="폴더 그리드"></td>
<td width="33%"><img src="docs/images/phone-library.png" alt="보관함 화면"></td>
<td width="33%"><img src="docs/images/phone-settings.png" alt="설정 화면"></td>
</tr>
<tr>
<td align="center">폴더 보기</td>
<td align="center">라이브러리</td>
<td align="center">설정 및 스타일</td>
</tr>
</table>

- **시네마 히어로 홈**: 16:10 대형 히어로 배너, 이어보기 진행 바, 해상도/자막 배지(`4K`, `CC`), 빠른 액션 칩(파일 열기·네트워크 URL·프로스케일러·자막 설정)을 제공합니다.
- **풀스크린 글래스 플레이어**: 밝기/음량 스와이프, 구간 반복, 배속(`0.25x`~`4.0x`), 화면 잠금, 비율 맞춤 및 외곽선/박스형 자막 렌더링을 지원합니다.
- **보안 및 NPU 보조**: Android Keystore AES-256-GCM 기반 `SecureVault` 키 암호화와 지원 칩셋 NPU 오디오/ProScaler 가속 감지를 제공합니다. (`9.5 A1A1`에서 기존 YouTube 연동 기능은 모두 제거되었습니다.)
- **적응형 UI**: A 스타일(리퀴드 글래스) · G 스타일(플랫 카드), 라이트/다크, 폴더블 세로 레일 및 태블릿 사이드바를 지원합니다.

## 홈 화면 위젯

<table>
<tr>
<td width="50%"><img src="docs/images/widget-play-light.png" alt="플레이 클리어 글래스 위젯 라이트"></td>
<td width="50%"><img src="docs/images/widget-play-dark.png" alt="플레이 클리어 글래스 위젯 다크"></td>
</tr>
<tr>
<td align="center">클리어 리퀴드 글래스 위젯 (라이트)</td>
<td align="center">클리어 리퀴드 글래스 위젯 (다크)</td>
</tr>
</table>

최근/재생 중인 동영상, 타임라인 진행 막대, 빠른 컨트롤과 다음 동영상 2건을 홈 화면에서 바로 제어할 수 있습니다.

## 설치

**요구 사양:** Android 8.0 (API 26) 이상

1. [최신 릴리스](https://github.com/Bundelldebug/play-video-android/releases/latest)에서 `PlayVideo_Android.apk`를 받아 설치합니다(또는 **스테이트** 앱에서 업데이트).
2. 알 수 없는 출처 앱 설치 안내가 나타나면 허용합니다.

> **자체 서명 APK입니다.** Play 프로텍트 확인 메시지가 뜰 수 있습니다. 앱 내 업데이터는 GitHub Releases HTTPS URL과 기존 서명 인증서 SHA-256 일치를 검증합니다.

## 개인정보와 네트워크

- **기기 중심 저장**: 로컬 라이브러리, 폴더, 재생 위치, 설정은 기기 내부에만 저장됩니다.
- **네트워크 보안**: `usesCleartextTraffic=false`, HTTPS 전용 `network_security_config`, 자막 ZIP 압축 해제 상한(`4 MB` / `64`항목)이 적용되어 있습니다.

## 알려진 제한

- Robolectric 가상 환경 빌드 및 테스트(`OK (8 tests)`)는 통과했으나 **실기기 영상 디코딩, NPU 가속, 온라인 자막, 홈 화면 위젯 동작은 확인하지 못했습니다.**
- 문제는 [Issues](https://github.com/Bundelldebug/play-video-android/issues)에 Android 버전과 함께 남겨 주세요.

## 빌드

JDK 21 및 Android SDK Build-Tools 35(`aapt2`, `d8`, `zipalign`, `apksigner`)가 필요합니다.

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

빌드 후 `dist/PlayVideo_Android.apk`가 생성됩니다.

## 라이선스

[MIT License](LICENSE)

삼성전자 또는 Apple Inc.와 무관한 개인 오픈소스 프로젝트입니다.
