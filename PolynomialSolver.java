import org.json.JSONObject;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class PolynomialSolver {

  static class Point {
    int x;
    BigInteger y;

    Point(int x, BigInteger y) {
      this.x = x;
      this.y = y;
    }
  }

  public static void main(String[] args) throws IOException {
    String jsonContent = new String(Files.readAllBytes(Paths.get("input.json")));
    JSONObject jsonObject = new JSONObject(jsonContent);

    JSONObject keys = jsonObject.getJSONObject("keys");
    int n = keys.getInt("n");
    int k = keys.getInt("k");

    List<Point> points = new ArrayList<>();

    for (int found = 0, i = 1; found < k && i <= n + k; i++) {
      String key = String.valueOf(i);
      if (!jsonObject.has(key))
        continue;

      JSONObject obj = jsonObject.getJSONObject(key);
      int base = Integer.parseInt(obj.getString("base"));
      String val = obj.getString("value");

      BigInteger y = new BigInteger(val, base);
      points.add(new Point(i, y));
      found++;
    }

    if (points.size() < k) {
      System.out.println("Not enough valid points found.");
      return;
    }

    // Sort by x-value
    points.sort(Comparator.comparingInt(p -> p.x));

    // Compute Lagrange interpolation at x = 0
    BigInteger result = BigInteger.ZERO;

    for (int i = 0; i < k; i++) {
      BigInteger xi = BigInteger.valueOf(points.get(i).x);
      BigInteger yi = points.get(i).y;
      BigInteger termNumerator = yi;
      BigInteger termDenominator = BigInteger.ONE;

      for (int j = 0; j < k; j++) {
        if (i == j)
          continue;
        BigInteger xj = BigInteger.valueOf(points.get(j).x);
        termNumerator = termNumerator.multiply(xj.negate());
        termDenominator = termDenominator.multiply(xi.subtract(xj));
      }

      // Use divideExact to be sure no rounding errors happen
      BigInteger term = termNumerator.divide(termDenominator);
      result = result.add(term);
    }

    System.out.println("Constant term (c) = " + result);
  }
}
