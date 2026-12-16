# Лаб 15 — Git workflow, PR review, CI

**Нэр:** Э.Батхүлэг
**Оюутны код:** B232270040

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Maven төсөл: энгийн тооны машин + гурван хаалгатай CI (Checkstyle → Surefire → JaCoCo 80%).

## Орчин (`results/versions.txt`)

```
java version "23.0.2" 2025-01-21
Java(TM) SE Runtime Environment (build 23.0.2+7-58)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.2+7-58, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: D:\apache-maven-3.9.16-bin\apache-maven-3.9.16
Java version: 23.0.2, vendor: Oracle Corporation, runtime: D:\java
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

CI (GitHub Actions) нь JDK 17 (Temurin) дээр `mvn -B verify` ажиллуулна. Анхны төлөв: `results/mvn-verify-start.txt` — 4 тест, BUILD SUCCESS.

## Локал ажиллуулах

```bash
mvn verify
```

## 1. `main` салбарын хамгаалалт (Ruleset)

Ruleset `protect-main` (Settings → Rules → Rulesets), enforcement **Active**, bypass жагсаалт хоосон:

| Дүрэм | Тохиргоо |
|---|---|
| Require a pull request before merging | асаалттай; шаардлагатай approval = **0** (ганцаараа хувилбар — өөрийн PR-ыг approve хийх боломжгүй тул) |
| Require status checks to pass | `build` (CI-ийн job), **strict** — branch нь `main`-тай шинэчлэгдсэн байх |
| Block force pushes | асаалттай (`non_fast_forward`) |
| Restrict deletions | асаалттай |

Шалгалт: `main`-д шууд commit хийж push хийхэд татгалзсан (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Дараа нь локал commit-ыг `git reset --hard origin/main`-аар буцаасан.

## 2. PR #1 — `multiply`, `divide`

PR: https://github.com/hulgee209/F.CSA313-Lab15/pull/1 (squash merge)

- `feature/multiply-divide` салбар, `Calculator`-т `multiply`, `divide` (0-д хуваахад `IllegalArgumentException`) + 6 тест (нийт 10) — `results/mvn-verify-pr1.txt`.
- PR-ын тайлбар 3 хэсэгтэй: юу өөрчилсөн / яагаад / хэрхэн тестэлсэн.
- **Ганцаараа хувилбар:** PR нээгээд 1 цаг завсарлаж, дараа нь `review-checklist.md`-ээр өөрийн PR-ыг "шинэ нүдээр" review хийж, 3 inline сэтгэгдэл үлдээсэн. Засварын commit-ын дараа CI дахин ногоон болсны дараа merge хийсэн (`results/mvn-verify-pr1-review.txt` — 11 тест).

## 3. Review-ийн олдворууд

| Олдвор | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|
| `CalculatorTest.java:67` — `divideTruncatesTowardZero` зөвхөн хуваагдагч сөрөг үеийг шалгадаг; хуваагч сөрөг, хоёулаа сөрөг тохиолдол алга | 2. Тестүүд | **Зөвшөөрсөн, зассан** — `divide(7, -2) == -3`, `divide(-7, -2) == 3` нэмж тэмдгийн 4 хослолыг бүгдийг хамруулсан |
| `Calculator.java:35` — `divide(Integer.MIN_VALUE, -1)` overflow болж `Integer.MIN_VALUE` буцаана | 1. Зөв байдал | **Зөвшөөрсөн, баримтжуулсан** — exception нэмээгүй (`add`/`subtract`-тай нийцүүлж), Javadoc-д бичиж `divideMinValueByMinusOneOverflows` тест нэмсэн |
| `Calculator.java:23` — `multiply` overflow-д анхааруулгагүй wrap-around хийдэг; `Math.multiplyExact` хэрэглэх үү? | 1. Зөв байдал / 5. Дизайн | **Няцаасан** — `add`, `subtract` ч wrap-around хийдэг тул зөвхөн нэг аргад exception нэмбэл классын дүрэм зөрнө; оронд нь Javadoc-д тодорхой бичсэн |

Сэтгэгдэл бүрт PR дээр тусад нь хариу бичсэн.

## 4. PR #2 — CI-ийн хаалгууд PR-ыг блоклох нь

PR: https://github.com/hulgee209/F.CSA313-Lab15/pull/2

| Commit | CI | Лог |
|---|---|---|
| `feat: percent (deliberately bad)` — `Percent_Of`, хаалтгүй `if`, зайгүй операторууд, тестгүй | 🔴 Checkstyle | `results/pr2-1-checkstyle.txt` |
| `style: fix checkstyle violations in percentOf` — зөвхөн хэв маяг | 🔴 JaCoCo | `results/pr2-2-coverage.txt` |
| `test: cover percentOf including b == 0` — 3 тест | 🟢 | `results/pr2-3-green.txt` |

**Алхам 1 — Checkstyle (6 зөрчил):**

```
Calculator.java:[46,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
Calculator.java:[47,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
Calculator.java:[48,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
Calculator.java:[48,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
Calculator.java:[48,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
Calculator.java:[48,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
You have 6 Checkstyle violations.
```

**Алхам 2 — JaCoCo:** Checkstyle 0 зөрчил, 11 тест бүгд ногоон, гэхдээ

```
Rule violated for bundle lab15-review-ci: lines covered ratio is 0.70, but expected minimum is 0.80
```

**Алхам 3 — ногоон:** `percentOf`-д 3 тест (энгийн, сөрөг, `b == 0`) нэмсний дараа

```
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
All coverage checks have been met.
BUILD SUCCESS
```

CI ногоон болсны дараа squash merge хийсэн.

**Яагаад эхний логт JaCoCo гараагүй вэ?** Checkstyle нь Maven-ий амьдралын мөчлөгийн хамгийн эхний `validate` үе шатанд холбогдсон. Тэнд зөрчил олдмогц build зогсдог тул `test` (Surefire) болон `verify` (JaCoCo `check`) үе шатууд огт ажиллаагүй. Хаалгууд дараалсан учир нэг хаалгыг засахад дараагийнх нь л "харагдана" — 2-р commit-оор Checkstyle-ийг засахад л coverage-ийн асуудал илэрсэн.

## Дүгнэлт

Review нь CI огт барьж чадахгүй зүйлсийг олсон: `divide`-ийн тест хуваагч сөрөг үеийг алгассан, `divide(Integer.MIN_VALUE, -1)` overflow болдог — тестүүд бүгд ногоон, хамралт 80%-иас дээш байсан ч эдгээр нь логик/спецификацийн асуулт тул зөвхөн хүн (checklist-ийн "Зөв байдал", "Тестүүд" чиглэл) асууж чадсан.
Эсрэгээр CI нь хүн алгасах зүйлсийг тасралтгүй, ядрахгүй барьсан: PR #2-т `Percent_Of`-ийн 6 хэв маягийн зөрчил (нэршил, `{}`, зай), дараа нь тестгүй 3 мөрийн улмаас хамралт 0.70 болсныг commit бүр дээр автоматаар илрүүлж merge товчийг түгжсэн.
Хүн review хийхдээ хэв маягийн жижиг зүйлд анхаарлаа зарцуулах шаардлагагүй болсон нь CI-ийн хамгийн том ач тус байсан.
Лекц 15-ын "жижиг PR, түргэн эргэлт" зарчим батлагдсан: PR #1 (~50 мөр) нэг суултаар бүрэн уншигдаж 3 бодит олдвор гарсан, PR #2-ын commit бүр нэг л хаалгыг засдаг байсан тул CI улаан болох бүрт шалтгаан нь шууд ойлгомжтой байв.
Хэрэв multiply, divide, percentOf гурвыг нэг том PR-аар оруулсан бол улаан CI-ийн шалтгааныг ялгах, review-д бүх мөрийг анхааралтай унших хоёулаа хэцүү болох байсан.
Курсын төслүүддээ энэ процессыг хэрэглэнэ: `main`-ийг ruleset-ээр хамгаалж, CI-д Checkstyle + тест + хамралтын хаалга тавьж, PR бүрийг checklist-ээр (ганцаараа бол завсарлага авсны дараа) review хийнэ.

## Нэмэлт: AI ба хүний review-ийн харьцуулалт

Ижил PR #1-ийн diff-ийг AI (Claude Opus 5.5)-д checklist-ийн хамт өгөхөд 6 олдвор гарсан (`review-ai.md`); үүний 3 нь миний гараар олсон 3 сэтгэгдэлтэй яг давхацсан.
AI нэмж `multiply`-ийн Javadoc дутуу байгааг, мөн MAX/MIN хязгаарын (BVA) тест алга гэдгийг олсон — эхнийхийг хүлээн авч зассан.
Харин 1 олдвор (#6, PR-ын тайлбар/CI бүрдсэн эсэх) нь AI зөвхөн diff харсантай холбоотой худал дохио байсан нь 17% (няцаасан #1-ийг тооцвол 33%) бөгөөд лекцийн ~25%-тай ойролцоо.
AI нь хурдан, системтэй боловч төслийн контекст (жишээ нь `add`/`subtract`-ийн wrap-around дүрэм)-ийг мэдэхгүй тул шийдвэрийг хүн гаргах ёстой — AI-ийг review-ийн эхний шүүлтүүр болгон ашиглаж, олдвор бүрийг шалгаж байж хүлээн авах нь зөв.
