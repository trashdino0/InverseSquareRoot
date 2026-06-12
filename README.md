<div align="center">

# ⚡ Inverse Square Root Benchmark

### Fast Inverse Square Root (Quake III) vs `Math.sqrt` — A Java Benchmark

[![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=java)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)]()

</div>

---

## 📖 Overview

This project benchmarks the legendary **Fast Inverse Square Root** algorithm — famously used in the 1999 video game *Quake III Arena* — against the standard `Math.sqrt()` approach in Java.

The goal: **find the largest input value each algorithm can process within 1 second** (processing 10 million elements), using exponential scaling to probe computational limits.

---

## 🧠 The Algorithm

The Fast Inverse Square Root computes `1 / √x` using integer bit manipulation on IEEE 754 floating-point representation:

```java
static float fastInvSqrt(float number) {
    float x2 = number * 0.5f;
    float y  = number;
    int i = Float.floatToRawIntBits(y);   // Reinterpret bits as int
    i = 0x5f3759df - (i >> 1);            // Magic number & bit shift
    y = Float.intBitsToFloat(i);          // Reinterpret back as float
    y = y * (1.5f - (x2 * y * y));        // Newton-Raphson refinement
    return y;
}
```

### How it works

| Step | Description |
|------|-------------|
| **Bit Reinterpretation** | Treat the float's bits as an integer to perform logarithmic approximation via bit shifting |
| **Magic Constant** `0x5f3759df` | An empirically derived constant that minimizes approximation error |
| **Newton-Raphson** | One iteration of Newton's method dramatically improves accuracy to ~1% error |

> This algorithm was a breakthrough in the late 90s, offering ~4× speedup on hardware without dedicated `invsqrt` instructions.

---

## 📊 Benchmark Methodology

| Parameter | Value |
|-----------|-------|
| **Metric** | Maximum input value computable in < 1 second |
| **Batch Size** | 10,000,000 elements per test |
| **Scaling** | Exponential (`×2` each iteration) |
| **Warm-up** | JIT compilation warm-up before measurement |
| **Dead-code prevention** | Accumulator output consumed to prevent JIT elision |

The benchmark fills a large array with identical values, runs the computation over the entire array, and measures wall-clock time via `System.nanoTime()`. Input values are doubled each iteration until the 1-second threshold is exceeded.

---

## 🚀 Getting Started

### Prerequisites

- **Java 17+** (uses `java.nio.file.Files.writeString`)

### Run the Benchmark

```bash
# Compile
javac src/InvSqrtBenchmark.java -d out

# Run
java -cp out InvSqrtBenchmark
```

### Using an IDE

Open the project root in **IntelliJ IDEA** or **VS Code**, navigate to `src/InvSqrtBenchmark.java`, and run the `main` method.

---

## 📈 Sample Output

```
=================================================
  Fast Inverse Square Root vs Math.sqrt Benchmark
  Goal: Find the LARGEST value processable in < 1s
=================================================

[ Warming up JIT... ]
  Done.

[ Processing batches of 10,000,000 elements ]
Scaling up values exponentially to find the 1-second ceiling...
------------------------------------------------------------------------
Testing FastInvSqrt ceiling... Reached limit at input value: 1.28e+10
Testing Math.sqrt ceiling...   Reached limit at input value: 2.56e+10
------------------------------------------------------------------------

[ Visualizer: Largest Input Value Calculated in < 1 Second ]
(Values scaled logarithmically due to exponential size differences)

  Fast InvSqrt: ████████████████████████████████████████ (Max Input: 1.28e+10)
  Math.sqrt:    ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ (Max Input: 2.56e+10)

Raw data metrics saved to results_max_value.csv
```

> **Note:** Results vary by hardware, JVM version, and JIT optimization. Run it yourself to see your machine's ceiling.

---

## 📁 Project Structure

```
SquareRoot/
├── src/
│   └── InvSqrtBenchmark.java   # Main benchmark source
├── out/                         # Compiled bytecode (generated)
├── .gitignore                   # IntelliJ + IDE artifacts
├── SquareRoot.iml               # IntelliJ module file
└── README.md                    # This file
```

---

## 📚 References

- [Fast Inverse Square Root — Wikipedia](https://en.wikipedia.org/wiki/Fast_inverse_square_root)
- [0x5f3759df — Beyond3D Article](https://www.beyond3d.com/content/articles/8/)
- [Original Quake III Source Code (id Software)](https://github.com/id-Software/Quake-III-Arena)

---

## 🤝 Contributing

Contributions are welcome! Open an issue or submit a PR for:

- Additional benchmarks (e.g., `double` precision variants)
- JMH (Java Microbenchmark Harness) integration
- Platform-specific JIT analysis
- Alternative magic constant exploration

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.
