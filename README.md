# FreshMart Grocery Delivery System

Console application for CI6115 Programming III coursework 2. Written in plain Java, no frameworks or libraries.

## Requirements

- JDK 17 or newer (built and tested with JDK 21)

## Compile and run

Open a terminal in the project folder (`FreshMart` in the zip, `freshmart-grocery-delivery` when cloned from GitHub), the one that contains `src`.

Linux / macOS:

```
javac -d out $(find src -name "*.java")
java -cp out freshmart.FreshMartApp
```

Windows (PowerShell):

```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out freshmart.FreshMartApp
```

The project can also be opened in IntelliJ IDEA or NetBeans with `src` as the source folder; run `freshmart.FreshMartApp`.

## Logging in

- Administrator: username `admin`, password `admin123`
- Customers sign in with their NIC, no password. Register with option 3 in the main menu, then choose "Customer login".

## Sample data

Loaded at start-up so the system can be tried straight away. Dates are relative to the day the program is run.

- 14 products, P001 to P014, across the four categories (P003 and P007 are Low Stock, P004 and P011 are Out of Stock)
- Customers: Kasun Perera (NIC 199512345678) and Nimali Fernando (NIC 887654321V)
- ORD1001: Kasun, Placed, delivery in 3 days (can still be cancelled)
- ORD1002: Kasun, Out for Delivery (can not be cancelled)
- ORD1003: Nimali, Delivered, three categories with a product total over LKR 10,000 (so the discount applies)

Delivery dates are typed as `yyyy-MM-dd`, from tomorrow up to 14 days ahead.

## Known limit

Data is kept in memory only, so anything added is lost when the program closes.
