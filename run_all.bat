@echo off
REM ============================================================
REM  Java OOP Practice — Build & Run Script (Windows)
REM  Requires: Java 17+ 
REM  Check: java -version
REM ============================================================

echo Java OOP Practice - Build and Run
echo ===================================

set ROOT=%~dp0
set OUT=%ROOT%out
mkdir "%OUT%" 2>nul

echo Compiling all files...
javac -d "%OUT%" "%ROOT%encapsulation\BankAccountDemo.java"
javac -d "%OUT%" "%ROOT%encapsulation\MoneyDemo.java"
javac -d "%OUT%" "%ROOT%inheritance\AnimalHierarchyDemo.java"
javac -d "%OUT%" "%ROOT%inheritance\CompositionVsInheritanceDemo.java"
javac -d "%OUT%" "%ROOT%polymorphism\PolymorphismDemo.java"
javac -d "%OUT%" "%ROOT%abstraction\AbstractionDemo.java"
javac -d "%OUT%" "%ROOT%AllPillarsCombinedDemo.java"

echo.
echo All compiled. Running demos...
echo.

echo === Encapsulation: BankAccount ===
java -cp "%OUT%" encapsulation.BankAccountDemo
echo.

echo === Encapsulation: Money ===
java -cp "%OUT%" encapsulation.MoneyDemo
echo.

echo === Inheritance: Animal Hierarchy ===
java -cp "%OUT%" inheritance.AnimalHierarchyDemo
echo.

echo === Inheritance: Composition vs Inheritance ===
java -cp "%OUT%" inheritance.CompositionVsInheritanceDemo
echo.

echo === Polymorphism ===
java -cp "%OUT%" polymorphism.PolymorphismDemo
echo.

echo === Abstraction ===
java -cp "%OUT%" abstraction.AbstractionDemo
echo.

echo === ALL 4 Pillars Combined ===
java -cp "%OUT%" AllPillarsCombinedDemo
echo.

echo Done!
pause
