# AGENTS.md

## Project overview
나는 크게 유저, 포스트, 댓글 이렇게 3가지의 도메인을 가진 프로그램의 프론트를 만들 것이야
남색과 흰색으로 구성된 깔끔하고 보기 좋은 배경을 가진다.
로그인 및 회원 가입 기능은 우측 상단에 존재한다.

## Thymeleaf guidelines
- 템플릿 파일은 `src/main/resources/templates` 아래에 둔다.
- 정적 리소스는 `src/main/resources/static` 아래에 두고, 템플릿에서는 `@{/css/...}`, `@{/js/...}`, `@{/images/...}` 형식으로 참조한다.
- URL은 문자열로 직접 쓰지 말고 `th:href="@{/path}"`, `th:action="@{/path}"`, `th:src="@{/path}"`를 사용한다.
- 서버에서 내려주는 값은 `${...}`로 출력하고, 단순 문자열 결합보다 `|...|` 리터럴 치환을 우선 사용한다.
- 조건부 렌더링은 `th:if`, `th:unless`를 사용하고, 복잡한 조건식은 컨트롤러나 DTO에서 미리 계산한다.
- 반복 출력은 `th:each`를 사용하며, 템플릿 안에서 비즈니스 로직을 만들지 않는다.
- 폼 작성 시 `th:object`와 `th:field`를 우선 사용하고, 검증 에러는 `#fields.hasErrors(...)`, `th:errors`로 표시한다.
- 로그인 사용자 정보나 권한에 따른 UI는 Spring Security Thymeleaf dialect를 사용한다.
- 공통 레이아웃, 헤더, 푸터, 네비게이션은 fragment로 분리한다.
- 템플릿에는 가능한 한 표현 로직만 두고, 데이터 가공은 Controller, Service, DTO에서 처리한다.
- 흰색 바탕에는 검은색 계열의 글씨를 활용한다.



## Testing instructions
- PR 전에 반드시 `./gradlew test` 또는 Windows에서는 `.\gradlew.bat test`를 실행한다.
- Java 컴파일 확인은 `.\gradlew.bat compileJava`로 한다.
- 새 기능은 가능한 한 서비스/컨트롤러 테스트를 추가한다.
