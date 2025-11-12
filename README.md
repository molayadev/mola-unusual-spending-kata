# Unusual Spending Kata

Sistema de detección de gastos inusuales para tarjetas de crédito que analiza los pagos de los usuarios y genera alertas cuando el gasto en una categoría es al menos 50% mayor que el mes anterior.

## 📋 Descripción

El sistema compara los gastos del mes actual con el mes anterior por categorías (entretenimiento, restaurantes, viajes, etc.) y genera un email de alerta cuando se detectan gastos inusuales.

## 🚀 Requisitos

- Java 21
- Maven 3.x

## 📦 Instalación

```bash
git clone <repository-url>
cd unusual-spending-kata
mvn clean install
```

## 🔧 Uso

### Formato del archivo CSV

El sistema lee pagos desde archivos CSV con el siguiente formato:

```csv
product,category,price,date,userId
Netflix Subscription,entertainment,15.99,2025-10-15,user123
Restaurant Dinner,restaurants,85.00,2025-10-22,user123
Flight Ticket,travel,450.00,2025-11-05,user123
```

**Campos:**
- `product`: Nombre del producto/servicio
- `category`: Categoría del gasto (entertainment, restaurants, travel, etc.)
- `price`: Precio en formato decimal
- `date`: Fecha en formato `yyyy-MM-dd`
- `userId`: Identificador del usuario

### Ejecutar la aplicación

```bash
# Compilar el proyecto
mvn compile

# Ejecutar con Maven
mvn exec:java -Dexec.mainClass="com.creditcard.Application" \
  -Dexec.args="payments.csv user123"

# O ejecutar el JAR directamente
java -jar target/unusual-spending-kata-1.0-SNAPSHOT.jar payments.csv user123
```

**Parámetros:**
1. Ruta al archivo CSV con los pagos
2. ID del usuario a analizar

### Ejemplo de salida

Si se detectan gastos inusuales:

```
Subject: Unusual spending of $1076 detected!

Hello card user!

We have detected unusually high spending on your card in these categories:

* You spent $450 on travel
* You spent $250 on restaurants
* You spent $120 on entertainment

Love,
Your bank.
```

Si no hay gastos inusuales:
```
No unusual spending detected for user: user123
```

## 📊 Criterios de Detección

Un gasto se considera **inusual** cuando:

1. El gasto actual en una categoría es ≥ 50% mayor que el mes anterior
2. Es una categoría nueva (no existía el mes anterior) con gasto > $0

**Fórmula:**
```
incremento = (gasto_actual - gasto_anterior) / gasto_anterior
unusual = incremento >= 0.50
```

## 📁 Archivos de Ejemplo

El repositorio incluye varios archivos CSV de ejemplo:

- `payments.csv` - Ejemplo general
- `payments-case1.csv` - Múltiples categorías con unusual spending
- `payments-case2.csv` - Categorías nuevas
- `payments-case3.csv` - Mix de categorías normales y unusual
- `payments-case4.csv` - Sin unusual spending

## 🧪 Ejecutar Tests

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests específicos
mvn test -Dtest=UnusualSpendTriggerTest
mvn test -Dtest=UnusualSpendTriggerBetterTest

# Ejecutar con coverage
mvn test jacoco:report
```

## 📖 API Programática

### Uso básico

```java
import com.creditcard.LegacyUnusualSpendTrigger;

public class Example {
    public static void main(String[] args) throws IOException {
        LegacyUnusualSpendTrigger trigger = new LegacyUnusualSpendTrigger();
        String alert = trigger.checkUnusualSpending("payments.csv", "user123");
        
        if (alert != null) {
            System.out.println(alert);
        } else {
            System.out.println("No unusual spending detected");
        }
    }
}
```

## 🏗️ Estructura del Proyecto

```
unusual-spending-kata/
├── src/
│   ├── main/java/com/creditcard/
│   │   ├── Application.java                    # Punto de entrada
│   │   ├── IUnusualSpendTrigger.java          # Interfaz
│   │   ├── LegacyUnusualSpendTrigger.java     # Implementación mejorada
│   │   └── better/                             # Versión refactorizada
│   └── test/java/com/creditcard/
│       ├── UnusualSpendTriggerTest.java
│       └── UnusualSpendTriggerBetterTest.java
├── payments*.csv                               # Archivos de ejemplo
├── pom.xml
└── README.md
```

## 🔍 Casos de Uso Cubiertos

✅ Múltiples categorías con unusual spending  
✅ Categorías nuevas en el mes actual  
✅ Categorías que desaparecen  
✅ Sin unusual spending (gastos estables o reducidos)  
✅ Incremento exacto del 50%  
✅ Usuarios inexistentes  
✅ Mix de categorías normales y unusual  

## 🐛 Troubleshooting

### Error: "File not found"
Asegúrate de que la ruta al CSV es correcta. Usa rutas absolutas o relativas al directorio de ejecución.

### Error: "No unusual spending detected" cuando debería haber
Verifica que:
- El formato de fecha sea `yyyy-MM-dd`
- El userId coincida exactamente (case-sensitive)
- Los datos sean del mes actual y anterior

### Error de compilación con Java
Asegúrate de estar usando Java 21:
```bash
java -version
# Debe mostrar: java version "21.x.x"
```

## 📝 Licencia

Este es un proyecto educativo para práctica de refactoring y clean code.

## 👥 Contribuir

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📚 Recursos Adicionales

- [KATA.md](KATA.md) - Descripción original del ejercicio
- [TEST_CASES.md](TEST_CASES.md) - Documentación de casos de prueba
