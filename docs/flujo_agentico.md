# Flujo agéntico: Composite

Este documento explica el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso. También incluye la validación humana que hizo el equipo.

## 1. Objetivo

Construir con ayuda de un agente de IA un caso de uso en Java del proyecto personal (**Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**) que aplique el patrón **Composite**. El caso de uso modela el inventario como un árbol (edificio → laboratorios → mesas → equipos). Así, la misma operación sirve para un equipo suelto y para cualquier grupo.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Caso de uso, criterios de aceptación y entregables publicados en Classroom |
| SRS v0.1 del proyecto personal | Laboratorios, equipos de cómputo, registro de fallas y mantenimiento |
| Infografía de referencia | Material del docente sobre Composite |
| Proyectos anteriores de patrones | Mismas convenciones de estructura, README, UML y documentación |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Diseño de la jerarquía, generación de código, diagramas, infografía, documentación y publicación en GitHub |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones] → 1. Análisis → 2. Diseño del árbol → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se vio que el inventario de los laboratorios es naturalmente una jerarquía parte-todo. También se vio que la coordinación hace las mismas preguntas en cualquier nivel.
2. **Diseño del árbol.** El agente propuso:
   - La interfaz `ElementoInfraestructura` con 5 operaciones.
   - Tres hojas (computadora, impresora y proyector) con una base común.
   - Un solo compuesto, `GrupoInfraestructura`, que sirve para edificio, laboratorio y mesa.
   - Usar el diseño **seguro**: `agregar` y `quitar` solo en el compuesto.
   - Validar que no se formen ciclos.
3. **Generación del código.** El agente escribió las clases en las carpetas `componente`, `hoja`, `compuesto` y `cliente`, más `Principal` con cinco demostraciones.
4. **Ejecución.** Se compiló con `javac` y se ejecutó `Principal`. Los totales se comprobaron a mano:
   - LAB-1: 4 × 120 + 80 = **$560**.
   - Edificio: 560 + 300 + 80 = **$940** (9 equipos).
   - Después de quitar una PC y agregar dos: 940 − 120 + 240 = **$1,060** (10 equipos).
5. **Diagramas UML en SVG.** El agente generó dos diagramas:
   - `diagrama_clases.svg`, con los roles y la composición `hijos` de 0 a muchos.
   - `diagrama_secuencia.svg`, con el caso hoja contra el caso compuesto y los ciclos anidados de la recursión.
6. **Infografía y documentación.** El agente hizo `infografia_patron.png` y escribió el `README.md` y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se hizo commit, se subió al repositorio de GitHub y la URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/soporte/componente/ElementoInfraestructura.java` | Componente (interfaz común) |
| `src/main/java/soporte/hoja/EquipoBase.java` | Hoja (código común) |
| `src/main/java/soporte/hoja/Computadora.java` | Hoja concreta |
| `src/main/java/soporte/hoja/Impresora.java` | Hoja concreta |
| `src/main/java/soporte/hoja/Proyector.java` | Hoja concreta |
| `src/main/java/soporte/compuesto/GrupoInfraestructura.java` | Compuesto |
| `src/main/java/soporte/cliente/ReporteInventario.java` | Cliente |
| `src/main/java/soporte/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| Hay una interfaz común con las operaciones del cliente | `EquipoBase` y `GrupoInfraestructura` implementan `ElementoInfraestructura` | ✅ Aprobado |
| La hoja trabaja sin hijos | `EquipoBase` no tiene colección; `contarEquipos()` devuelve 1 | ✅ Aprobado |
| El compuesto administra hijos y permite agregar y quitar | Revisión de `agregar`, `quitar` y `obtenerHijos`; salida [4]: 9 → 10 equipos | ✅ Aprobado |
| Misma operación sobre hoja y compuesto con resultado recursivo | Salidas [1], [2] y [3]; los totales se recalcularon a mano | ✅ Aprobado |
| Se evitan los ciclos | Salida [5c]: el intento de meter LAB-1 dentro de su propia mesa se rechaza | ✅ Aprobado |
| El README explica los roles y las diferencias que oculta la interfaz | Lectura y discusión en equipo de la sección 2 del README | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Los diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones del equipo (no del agente):**
- Usar el inventario de infraestructura como caso de uso.
- Fijar los costos de ejemplo de mantenimiento.
- Elegir el diseño seguro en lugar del transparente.
- Rechazar los ciclos con una excepción.
- Aprobar la versión final antes de subirla.
