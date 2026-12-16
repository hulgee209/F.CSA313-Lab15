# PR #1 — AI туслахын review (Хэсэг 3, ганцаараа хувилбар)

- **AI:** Claude Opus 5.5 (Anthropic, `claude-opus-5-5`), Claude Code доторх тусдаа агент (өмнөх контекстгүй)
- **Огноо:** 2026-12-16
- **AI-д өгсөн:** PR #1-ийн diff (`git diff main feature/multiply-divide -- src`) ба `review-checklist.md`. PR-ын тайлбар, CI-ийн төлөвийг өгөөгүй.

## Prompt

```
Миний Pull Request-ийн diff-ийг review-checklist.md-ийн 6 чиглэлээр (Correctness, Tests, Readability, Security, Design, Process) review хий. Олдвор бүрт: дугаар, чиглэл, файл ба мөр (diff-ийн шинэ файлын мөрийн дугаар), олдвор/асуулт, ноцтой байдал (high/medium/low). Олдвор байхгүй чиглэлд "олдвор алга" гэж бич. Монгол хэлээр хариул.
```

## Миний шийдвэр (AI-ийн олдвор бүрээр)

| AI # | Олдвор | Шийдвэр | Үндэслэл |
|---|---|---|---|
| 1 | `multiply` overflow → `multiplyExact` | **Няцаасан** (кодыг өөрчлөөгүй), Javadoc-д баримтжуулсан | `add`, `subtract` ч wrap-around хийдэг; зөвхөн нэг үйлдэлд exception нэмбэл классын дүрэм зөрнө. Миний inline сэтгэгдэл (Calculator.java:23)-тэй ижил |
| 2 | `divide(MIN_VALUE, -1)` overflow | **Хүлээн авсан** | Javadoc-д баримтжуулж, `divideMinValueByMinusOneOverflows` тест нэмсэн. Миний inline сэтгэгдэл (Calculator.java:35)-тэй ижил |
| 3 | MAX/MIN-ийн BVA тест алга | **Хэсэгчлэн** | `divide(MIN_VALUE, -1)` тест нэмсэн; multiply-ийн overflow тест нэмээгүй — wrap-around нь Java хэлний шинж, бидний логик биш |
| 4 | Хуваагч сөрөг үеийн тест алга | **Хүлээн авсан** | `divide(7, -2)`, `divide(-7, -2)` нэмсэн. Миний inline сэтгэгдэл (CalculatorTest.java:67)-тэй ижил |
| 5 | `multiply`-ийн Javadoc overflow-ийг хэлэхгүй | **Хүлээн авсан** | Javadoc-д нэмсэн |
| 6 | PR-ын тайлбар, CI харагдахгүй — бүрдсэн үү? | **Худал дохио** | PR-ын тайлбар юу/яагаад/хэрхэн гэсэн 3 хэсэгтэй, CI `build` ногоон. AI зөвхөн diff харсан тул шалгаж чадаагүй |

AI-ийн 6 олдвороос 1 нь (#6) худал дохио = **17%**, #1 нь бодит ажиглалт боловч засах шаардлагагүй гэж няцаасан; хоёуланг нь
тооцвол 2/6 = 33%. Лекц 15-ын ~25%-тай ойролцоо.

## AI-ийн ТҮҮХИЙ гаралт (өөрчлөлтгүй)

# PR #1 — Code review (Calculator: multiply, divide)

Мөрийн дугаарууд нь diff-ийн **шинэ файлын** мөрийн дугаар.

| # | Чиглэл | Файл:мөр | Олдвор / асуулт | Ноцтой байдал |
|---|--------|----------|-----------------|---------------|
| 1 | Correctness | `src/main/java/mn/edu/must/sqat/Calculator.java:23` | `a * b` нь `int`-ийн хязгаараас хэтэрвэл (жишээ нь `multiply(Integer.MAX_VALUE, 2)` → `-2`) ямар ч анхааруулгагүйгээр буруу утга буцаана. Хамгийн их/бага утгын (BVA) үед энэ зөв үйлдэл мөн үү? `Math.multiplyExact(a, b)` ашиглаж `ArithmeticException` шидэх, эсвэл энэ үйлдлийг баримтжуулахыг санал болгож байна. | medium |
| 2 | Correctness | `src/main/java/mn/edu/must/sqat/Calculator.java:35` | `divide(Integer.MIN_VALUE, -1)` үед overflow болж `Integer.MIN_VALUE` (сөрөг) буцаана, үнэн хариу нь `2147483648` int-д багтахгүй. Энэ хязгаарын тохиолдлыг яаж зохицуулах вэ? (`Math.floorDiv` биш, харин тусгай шалгалт эсвэл `ArithmeticException`.) | medium |
| 3 | Tests | `src/test/java/mn/edu/must/sqat/CalculatorTest.java:37-76` | Хязгаарын утгын (BVA) тест алга: `Integer.MAX_VALUE`/`MIN_VALUE` оролцсон multiply болон `divide(Integer.MIN_VALUE, -1)` тестлэгдээгүй. 1, 2-р олдворын үйлдлийг тестээр тогтоож өгөх хэрэгтэй. | medium |
| 4 | Tests | `src/test/java/mn/edu/must/sqat/CalculatorTest.java:65-68` | `divideTruncatesTowardZero` зөвхөн хуваагдагч сөрөг үеийг шалгаж байна. Хуваагч сөрөг (`divide(7, -2) == -3`) болон хоёулаа сөрөг (`divide(-7, -2) == 3`) тохиолдлыг нэмэхийг санал болгож байна. | low |
| 5 | Readability | `src/main/java/mn/edu/must/sqat/Calculator.java:21` | `multiply`-ийн Javadoc ("Хоёр тооны үржвэр.") overflow үед юу болохыг хэлэхгүй байна; `divide`-ийн Javadoc шиг хязгаарын үйлдлийг ("яагаад/юу болох") тайлбарлавал зүгээр. | low |
| 6 | Process | (PR бүхэлдээ) | Diff-ээс PR-ын тайлбар ("юу + яагаад + хэрхэн тестэлсэн"), commit-ын мессеж, CI-ийн төлөв харагдахгүй байна — эдгээр бүрдсэн үү, CI ногоон уу? PR-ын хэмжээ (~50 мөр) жижиг, сайн. | low |

## Чиглэл тус бүрийн дүгнэлт

- **1. Correctness** — олдвор #1, #2. Хуваарь 0-ийн тохиолдол (мөр 32–34) зөв зохицуулагдсан, off-by-one алдаа алга.
- **2. Tests** — олдвор #3, #4. Шинэ код бүр тесттэй, тестүүд утга шалгадаг, exception зам болон мессеж (мөр 73–75) тестлэгдсэн, тестийн нэр/DisplayName ойлгомжтой.
- **3. Readability** — олдвор #5. Нэршил тодорхой, функцууд богино, давхардал алга.
- **4. Security** — олдвор алга. Нууц мэдээлэл хатуу бичигдээгүй, алдааны мессеж дотоод бүтэц задруулахгүй.
- **5. Design** — олдвор алга. Методууд `Calculator` класст зөв орсон, `public` гишүүд TODO-д заасан шаардлагын дагуу, `IllegalArgumentException` мөн TODO-д заасан ёсоор.
- **6. Process** — олдвор #6.

**Нийт олдвор: 6** (high: 0, medium: 3, low: 3)
