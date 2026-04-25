╔══════════════════════════════════════════════════════════════╗
║         JAVA OOP PILLARS — INTERVIEW PRACTICE CODE          ║
║         Tech Lead Prep · EU Edition (FR / NL / DE)         ║
╚══════════════════════════════════════════════════════════════╝

REQUIREMENTS
────────────
Java 17 or higher (for records, pattern matching instanceof)
Check: java -version

PROJECT STRUCTURE
─────────────────
java_oop_practice/
│
├── encapsulation/
│   ├── BankAccountDemo.java     ← Pillar 1: private fields, behaviour methods,
│   │                               Tell-Don't-Ask, invariant enforcement
│   └── MoneyDemo.java           ← Strongest form: Java record (immutable VO),
│                                   compact constructor, value equality
│
├── inheritance/
│   ├── AnimalHierarchyDemo.java ← Pillar 2: abstract class, @Override, super(),
│   │                               IS-A relationship, runtime polymorphism
│   └── CompositionVsInheritanceDemo.java
│                                ← java.util.Stack mistake vs composition fix,
│                                   exception hierarchy (IS-A done right)
│
├── polymorphism/
│   └── PolymorphismDemo.java    ← Pillar 3: runtime (dynamic dispatch, vtable),
│                                   compile-time (overloading), Strategy pattern,
│                                   covariant return, instanceof pattern matching
│
├── abstraction/
│   └── AbstractionDemo.java     ← Pillar 4: interface vs abstract class,
│                                   Template Method Pattern, default methods,
│                                   interface + abstract class together
│
├── AllPillarsCombinedDemo.java  ← ALL 4 pillars in one real-world system
│                                   (Order Management: Money, Discount, Payment)
│
├── run_all.sh                   ← Mac / Linux: compile + run all in one go
├── run_all.bat                  ← Windows: compile + run all in one go
└── README.txt                   ← This file

HOW TO RUN
──────────

Option A — Run all demos (recommended):
  Mac/Linux:   chmod +x run_all.sh && ./run_all.sh
  Windows:     run_all.bat

Option B — Compile & run individually:
  javac -d out encapsulation/BankAccountDemo.java
  java  -cp out encapsulation.BankAccountDemo

  javac -d out encapsulation/MoneyDemo.java
  java  -cp out encapsulation.MoneyDemo

  javac -d out inheritance/AnimalHierarchyDemo.java
  java  -cp out inheritance.AnimalHierarchyDemo

  javac -d out inheritance/CompositionVsInheritanceDemo.java
  java  -cp out inheritance.CompositionVsInheritanceDemo

  javac -d out polymorphism/PolymorphismDemo.java
  java  -cp out polymorphism.PolymorphismDemo

  javac -d out abstraction/AbstractionDemo.java
  java  -cp out abstraction.AbstractionDemo

  javac -d out AllPillarsCombinedDemo.java
  java  -cp out AllPillarsCombinedDemo

Option C — Open in IntelliJ IDEA / Eclipse:
  File → Open → select the java_oop_practice folder
  Right-click any Demo file → Run

WHAT EACH FILE TEACHES (interview angle)
─────────────────────────────────────────

BankAccountDemo.java
  • Why public fields are dangerous
  • Tell, Don't Ask principle
  • How behaviour methods enforce invariants
  Interview Q: "Isn't encapsulation just getters and setters?"
  Answer: "No — it's about protecting invariants via behaviour methods."

MoneyDemo.java
  • Java 16 record — strongest encapsulation
  • Immutability — operations return NEW instances
  • Value equality vs reference equality
  Interview Q: "When would you make a class immutable?"
  Answer: "Value objects, DTOs, cache keys, concurrent shared state."

AnimalHierarchyDemo.java
  • abstract class, abstract method (MUST override)
  • @Override safety net, super() chain
  • Polymorphic loop — no instanceof
  Interview Q: "Can you override a static method?"
  Answer: "No — static methods are hidden, not overridden. Not polymorphic."

CompositionVsInheritanceDemo.java
  • The famous JDK mistake: java.util.Stack extends Vector
  • Composition as the fix — HAS-A vs IS-A
  • Exception hierarchy — correct IS-A usage
  Interview Q: "When do you prefer composition over inheritance?"
  Answer: "When the IS-A test fails, or you only need some behaviours."

PolymorphismDemo.java
  • Runtime (vtable dispatch) vs compile-time (overloading)
  • Strategy pattern — PaymentGateway
  • Covariant return types
  • Pattern matching instanceof (Java 16+)
  Interview Q: "What is dynamic dispatch?"
  Answer: "Runtime selection of method via vtable based on actual object type."

AbstractionDemo.java
  • Interface = pure contract; abstract class = partial implementation
  • Template Method Pattern (fixed skeleton + variant steps)
  • Default methods (Java 8+) — interface evolution
  • Interface + abstract class combined (best practice)
  Interview Q: "Abstract class vs interface — when to choose?"
  Answer: "Interface when unrelated classes need the capability;
           abstract class when you need shared state or Template Method."

AllPillarsCombinedDemo.java
  • Real-world system showing all 4 pillars working TOGETHER
  • No instanceof checks anywhere — design shows clean OOP
  Interview scenario: "Design an order management system."

RECOMMENDED STUDY ORDER (aligns with 3-week roadmap)
──────────────────────────────────────────────────────
Day 1  → BankAccountDemo.java, MoneyDemo.java
Day 2  → AnimalHierarchyDemo.java, CompositionVsInheritanceDemo.java
Day 3  → PolymorphismDemo.java
Day 4  → AbstractionDemo.java
Day 5  → AllPillarsCombinedDemo.java (pull it all together)
Day 6+ → Modify examples: add new shapes, payment gateways, discount types

Good luck! ☕ 🚀
