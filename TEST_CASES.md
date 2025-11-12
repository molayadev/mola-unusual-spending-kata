# Casos de Prueba - Unusual Spending Kata

## Archivos CSV Creados

### 📄 payments-case1.csv - Múltiples categorías con unusual spending
**Usuario:** user1  
**Escenario:** Varias categorías con incrementos significativos (>50%)

| Categoría | Octubre 2025 | Noviembre 2025 | Incremento | ¿Unusual? |
|-----------|--------------|----------------|------------|-----------|
| entertainment | $15.99 | $120.00 | 651% | ✅ SÍ |
| restaurants | $80.00 | $250.00 | 212% | ✅ SÍ |
| golf | $200.00 | $450.00 | 125% | ✅ SÍ |
| groceries | $100.00 | $105.00 | 5% | ❌ NO |

**Resultado esperado:** Alerta con 3 categorías (entertainment, restaurants, golf)

---

### 📄 payments-case2.csv - Categorías nuevas que no existían antes
**Usuario:** user2  
**Escenario:** Aparición de nueva categoría + incrementos en categorías existentes

| Categoría | Octubre 2025 | Noviembre 2025 | Incremento | ¿Unusual? |
|-----------|--------------|----------------|------------|-----------|
| entertainment | $50.00 | $150.00 | 200% | ✅ SÍ |
| restaurants | $40.00 | $200.00 | 400% | ✅ SÍ |
| transport | $60.00 | $90.00 | 50% | ✅ SÍ |
| **travel** | **$0.00** | **$1,300.00** | **∞** | ✅ **SÍ (NUEVA)** |

**Resultado esperado:** Alerta con 4 categorías incluyendo la nueva categoría "travel"

---

### 📄 payments-case3.csv - Múltiples categorías nuevas y costosas
**Usuario:** user3  
**Escenario:** Mes actual con más categorías que el anterior, incluyendo gastos altos en nuevas categorías

| Categoría | Octubre 2025 | Noviembre 2025 | Incremento | ¿Unusual? |
|-----------|--------------|----------------|------------|-----------|
| groceries | $150.00 | $160.00 | 6.67% | ❌ NO |
| transport | $80.00 | $85.00 | 6.25% | ❌ NO |
| bills | $120.00 | $125.00 | 4.17% | ❌ NO |
| shopping | $300.00 | $750.00 | 150% | ✅ SÍ |
| **electronics** | **$0.00** | **$1,200.00** | **∞** | ✅ **SÍ (NUEVA)** |
| **entertainment** | **$0.00** | **$400.00** | **∞** | ✅ **SÍ (NUEVA)** |

**Características especiales:**
- 2 categorías nuevas (electronics, entertainment)
- 3 categorías con incremento bajo (<50%)
- 1 categoría con incremento alto (shopping: 150%)

**Resultado esperado:** Alerta con 3 categorías (shopping, electronics, entertainment)

---

### 📄 payments-case4.csv - Sin unusual spending
**Usuario:** user4  
**Escenario:** Todas las categorías con disminución de gasto

| Categoría | Octubre 2025 | Noviembre 2025 | Cambio | ¿Unusual? |
|-----------|--------------|----------------|--------|-----------|
| entertainment | $25.00 | $20.00 | -20% | ❌ NO |
| food | $15.00 | $12.00 | -20% | ❌ NO |
| education | $80.00 | $75.00 | -6.25% | ❌ NO |
| health | $100.00 | $95.00 | -5% | ❌ NO |

**Resultado esperado:** Sin alerta (Optional.empty())

---

## Tests Unitarios Implementados

### ✅ `testCase1_MultipleCategoriesWithUnusualSpending`
Verifica que se detecten múltiples categorías con incremento >50%

### ✅ `testCase2_NewCategoriesInCurrentMonth`
Verifica que las categorías nuevas se detecten como unusual spending

### ✅ `testCase3_MultipleNewExpensiveCategories`
Verifica manejo de múltiples categorías nuevas con gastos altos

### ✅ `testCase4_NoUnusualSpending`
Verifica que NO se genere alerta cuando todos los gastos disminuyen

### ✅ `testCase5_CategoriesDisappearInCurrentMonth`
Verifica que el sistema maneje categorías que desaparecen sin errores

### ✅ `testEmailFormatIsCorrect`
Verifica el formato correcto del email según especificación

### ✅ `testNonExistentUserReturnsEmpty`
Verifica que usuarios inexistentes retornen Optional.empty()

### ✅ `testExact50PercentIncreaseTriggers`
Verifica que exactamente 50% de incremento genere alerta

---

## Cómo Ejecutar los Tests

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar solo los tests de UnusualSpendTriggerBetter
mvn test -Dtest=UnusualSpendTriggerBetterTest

# Ejecutar un test específico
mvn test -Dtest=UnusualSpendTriggerBetterTest#testCase1_MultipleCategoriesWithUnusualSpending
```

---

## Cobertura de Escenarios

✅ Múltiples categorías con unusual spending  
✅ Categorías nuevas en mes actual  
✅ Categorías que desaparecen  
✅ Sin unusual spending (todos disminuyen)  
✅ Incremento exacto del 50%  
✅ Validación de formato de email  
✅ Usuario inexistente  
✅ Múltiples categorías nuevas simultáneas  
✅ Mix de categorías normales y unusual  

---

## Threshold Configurado

**UNUSUAL_SPENDING_THRESHOLD = 0.50 (50%)**

Una categoría se considera "unusual" si:
- El gasto actual es ≥ 50% mayor que el mes anterior, O
- Es una categoría nueva con gasto > $0
- Si no hay gasto de una categoria en el mes actual, pero si en el mes anterior no se considera Inusual.
