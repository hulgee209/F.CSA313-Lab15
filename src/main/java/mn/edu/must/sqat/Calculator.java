package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>Эхлэлийн код: add, subtract бэлэн байгаа.
 * PR #1-ээр multiply, divide-ыг тесттэй нь хамт нэмнэ.</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /**
     * Хоёр тооны үржвэр.
     *
     * <p>int-ийн хязгаараас хэтэрвэл add, subtract-тай адил Java-ийн int дүрмээр
     * wrap-around хийнэ (exception шидэхгүй).</p>
     */
    public int multiply(int a, int b) {
        return a * b;
    }

    /**
     * Бүхэл хуваалт: үр дүнг тэг рүү таслана (divide(-7, 2) == -3).
     *
     * <p>Цорын ганц overflow: divide(Integer.MIN_VALUE, -1) == Integer.MIN_VALUE
     * (Java-ийн int дүрэм, add/subtract-тай нийцтэй).</p>
     *
     * @throws IllegalArgumentException b == 0 үед
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        return a / b;
    }

    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
