# Patrón Composite: inventario de infraestructura de los laboratorios

Este es un caso de uso del proyecto personal **Sistema de Gestión de Soporte Técnico para Laboratorios de Informática** del Centro Universitario Hidalguense. Está implementado en Java con el patrón estructural **Composite** (GoF).

---

## 1. Problema y caso de uso

### Problema
El área de soporte administra equipos que están organizados en una **jerarquía**:

```
Edificio C - Cómputo
├── Laboratorio LAB-1
│   ├── Mesa 1 → PC-01, PC-02 (falla)
│   ├── Mesa 2 → PC-03, PC-04
│   └── Impresora IMP-01
├── Laboratorio LAB-2
│   ├── Mesa 1 → PC-05, PC-06 (falla)
│   └── Proyector PRY-01 (falla)
└── Impresora IMP-COORD
```

La coordinación hace las mismas preguntas en **cualquier nivel**: ¿cuántos equipos hay?, ¿cuánto cuesta su mantenimiento al mes?, ¿cuáles tienen falla? A veces pregunta por una sola computadora, a veces por una mesa, un laboratorio o el edificio completo.

Sin el patrón, el código tendría que usar `if` para saber si el elemento es un equipo o un grupo. También necesitaría un ciclo distinto para cada nivel (edificio, laboratorio, mesa) y habría que cambiarlo cada vez que se agregue un nivel nuevo.

### Caso de uso: *Generar el reporte de inventario*
- **Actor:** coordinador de laboratorio (a través del módulo de reportes).
- **Flujo principal:**
  1. El coordinador elige un elemento: un equipo, una mesa, un laboratorio o el edificio.
  2. El sistema muestra su estructura, el total de equipos, el costo mensual de mantenimiento y los equipos con falla.
- **Flujo alterno:** el inventario cambia. Se da de baja un equipo (**quitar**) o llega uno nuevo (**agregar**), y los totales se recalculan solos.
- **Regla:** un grupo no puede contenerse a sí mismo, porque eso formaría un ciclo.

---

## 2. Patrón aplicado: Composite

> El patrón compone objetos en estructuras de **árbol** (parte-todo). Así el cliente trata **igual** a un elemento individual y a un grupo de elementos.

### Roles

| Rol | Clase | Responsabilidad |
|---|---|---|
| **Componente** | `componente/ElementoInfraestructura` (interfaz) | Declara las operaciones comunes que el cliente usa con **cualquier** elemento: `nombre()`, `contarEquipos()`, `costoMantenimiento()`, `equiposConFalla()` y `mostrar()`. |
| **Hoja** | `hoja/EquipoBase` (abstracta) → `Computadora`, `Impresora`, `Proyector` | Representa un equipo individual. **No tiene hijos**: responde cada operación directamente (`contarEquipos()` devuelve 1 y el costo es el suyo). |
| **Compuesto** | `compuesto/GrupoInfraestructura` (edificio, laboratorio o mesa) | Administra una **colección de componentes**, que pueden ser hojas u otros grupos. Permite `agregar()` y `quitar()` hijos. Cada operación **recorre recursivamente** a sus hijos y combina los resultados (suma o une). |
| **Cliente** | `cliente/ReporteInventario` | Solo conoce `ElementoInfraestructura`. Llama la **misma** operación sin saber si recibió una hoja o un árbol completo. |

### Cómo cumple los criterios de aceptación
- **Interfaz común:** `ElementoInfraestructura` tiene las operaciones que el cliente necesita. Las hojas y el compuesto la implementan.
- **La hoja trabaja sin hijos y el compuesto administra la colección:**
  ```java
  // Hoja (EquipoBase)
  public int contarEquipos() {
      return 1;
  }

  // Compuesto (GrupoInfraestructura)
  public int contarEquipos() {
      int total = 0;
      for (ElementoInfraestructura hijo : hijos) {
          total += hijo.contarEquipos();   // el hijo puede ser otro grupo → recursión
      }
      return total;
  }
  ```
  El compuesto también tiene `agregar(elemento)`, `quitar(elemento)`, `obtenerHijos()` y `contiene(elemento)`.
- **Misma operación sobre hoja y compuesto** (salida del programa):

  | Llamada del cliente | Elemento | Resultado |
  |---|---|---|
  | `reporte.generar(..., pc02)` | Hoja | 1 equipo · $120.00/mes · falla: PC-02 |
  | `reporte.generar(..., lab1)` | Compuesto (2 niveles) | 5 equipos · $560.00/mes · falla: PC-02 |
  | `reporte.generar(..., edificio)` | Compuesto (3 niveles) | 9 equipos · $940.00/mes · fallas: PC-02, PC-06, PRY-01 |

  Cálculo recursivo del edificio: LAB-1 (2 + 2 + 1 = 5) + LAB-2 (2 + 1 = 3) + IMP-COORD (1) = **9**. En pesos: 560 + 300 + 80 = **$940**.

### ¿Cuándo la interfaz uniforme puede ocultar diferencias entre hoja y compuesto?
La ventaja del patrón es que el cliente no distingue entre hoja y compuesto. Esa misma ventaja **esconde diferencias reales**, que el programa muestra en la parte [5]:

1. **Agregar y quitar hijos solo tiene sentido en el compuesto.** En este proyecto se usó el diseño **seguro**: `agregar()` y `quitar()` están solo en `GrupoInfraestructura`. Por eso, si el cliente quiere agregar algo, primero debe saber qué tiene (`instanceof GrupoInfraestructura`). Con el diseño **transparente**, esos métodos estarían en la interfaz y la hoja tendría que lanzar `UnsupportedOperationException`. El error aparecería al ejecutar y no al compilar.
2. **Un grupo vacío se parece a una hoja.** Para el cliente, una mesa sin equipos es solo un `ElementoInfraestructura` que devuelve 0 equipos. Por la interfaz no se sabe si es un grupo vacío o un elemento sin equipos.
3. **El costo de la operación es muy distinto.** En una hoja, `contarEquipos()` es inmediato. En el edificio recorre todo el árbol. Si el cliente lo llama dentro de un ciclo, puede ser lento con árboles grandes, y la interfaz no lo advierte. Por ejemplo, `mostrar()` llama a `contarEquipos()` en cada nivel, así que se recorren subárboles varias veces.
4. **Riesgo de ciclos.** Si un grupo se agregara dentro de uno de sus propios descendientes, la recursión sería infinita. La interfaz no lo impide, así que `agregar()` lo valida con `contiene()` y lanza `IllegalArgumentException`.
5. **Reglas de dominio que se pierden.** La interfaz permitiría meter un edificio dentro de una mesa, porque ambos son `ElementoInfraestructura`. Si el negocio necesita reglas de ese tipo, como "una mesa solo contiene equipos", el compuesto las tiene que validar por su cuenta.

---

## 3. Estructura de carpetas

```
Patrones-estructurales-GoF-Composite-Compuesto-/
├── README.md
├── pom.xml
├── .gitignore
├── docs/
│   ├── flujo_agentico.md
│   ├── infografia_patron.png
│   └── uml/
│       ├── diagrama_clases.svg
│       └── diagrama_secuencia.svg
└── src/main/java/soporte/
    ├── Principal.java                       ← demostración ejecutable
    ├── componente/
    │   └── ElementoInfraestructura.java     ← Componente (interfaz común)
    ├── hoja/
    │   ├── EquipoBase.java                  ← Hoja (código común)
    │   ├── Computadora.java                 ← Hoja concreta
    │   ├── Impresora.java                   ← Hoja concreta
    │   └── Proyector.java                   ← Hoja concreta
    ├── compuesto/
    │   └── GrupoInfraestructura.java        ← Compuesto (edificio, laboratorio o mesa)
    └── cliente/
        └── ReporteInventario.java           ← Cliente
```

---

## 4. Requisitos

- **Java 17** o superior (JDK). Se probó con OpenJDK 21.
- No requiere dependencias externas, base de datos ni conexión a red.
- Maven es opcional.

---

## 5. Instrucciones para ejecutar

### Opción A: solo con el JDK
```bash
git clone https://github.com/cuh512510640-sys/Patrones-estructurales-GoF-Composite-Compuesto-.git
cd Patrones-estructurales-GoF-Composite-Compuesto-

# Compilar
javac -encoding UTF-8 -d out $(find src -name "*.java")

# Ejecutar
java -cp out soporte.Principal
```

En Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out soporte.Principal
```

### Opción B: con Maven
```bash
mvn -q compile
java -cp target/classes soporte.Principal
```

### Salida esperada (resumen)
```
[1] Hoja PC-02              → 1 equipo  · $120.00/mes · falla: PC-02
[2] Compuesto LAB-1         → 5 equipos · $560.00/mes · falla: PC-02
[3] Compuesto edificio      → 9 equipos · $940.00/mes · fallas: PC-02, PC-06, PRY-01
[4] Quitar PC-06, agregar PC-07 y una mesa con PC-08 → 10 equipos · $1,060.00/mes
[5] Diferencias ocultas: grupo vacío vs hoja, solo el compuesto acepta hijos, ciclo rechazado
```

---

## 6. Documentación adicional

- Diagrama de clases: [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg)
- Diagrama de secuencia: [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg)
- Infografía: [`docs/infografia_patron.png`](docs/infografia_patron.png)
- Flujo agéntico: [`docs/flujo_agentico.md`](docs/flujo_agentico.md)
