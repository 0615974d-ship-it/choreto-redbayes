
# choredesianas57

Aplicación Android desarrollada para la asignatura Modelos Probabilistas, que permite construir, visualizar y consultar redes bayesianas mediante el método de eliminación de variables.

## Funcionalidades

- Creación y modificación de redes de 3 a 10 nodos.
- Configuración de estados, relaciones y tablas CPT.
- Visualización gráfica de redes bayesianas.
- Validación de grafos dirigidos acíclicos (DAG).
- Consultas individuales y conjuntas con o sin evidencia.
- Importación y exportación de redes mediante JSON.
- Generación de reportes mediante impresión o PDF.
- Validación de datos y manejo de errores.

## Tecnologías y requisitos

- Java 11.
- Android Studio y Gradle.
- Android 8.0 o superior (API 26).
- Android SDK 37 para compilar.
- JUnit 4 y org.json para pruebas locales.

Desarrollado en GNU/Linux y probado en Android.

## Arquitectura

- `NodoBayesiano`: representación de variables.
- `RedBayesiana`: administración de la red.
- `TablaCPT`: distribuciones de probabilidad.
- `Factor`: operaciones probabilísticas.
- `MotorInferencia`: eliminación de variables.
- `GestorJSON`: almacenamiento y recuperación.
- `ReporteRed`: generación de reportes.
- `MainActivity`, `EditorCPT` y `VistaRedBayesiana`: interfaz gráfica.

## Instalación

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/0615974d-ship-it/choreto-redbayes.git
   ```

2. Abrir el proyecto en Android Studio.
3. Sincronizar Gradle.
4. Ejecutar en un dispositivo Android o emulador.

## Compilación y pruebas

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

APK generado:

`app/build/outputs/apk/debug/app-debug.apk`

Informe de pruebas:

`app/build/reports/tests/testDebugUnitTest/index.html`

## Formato de almacenamiento

Se utiliza JSON con codificación UTF-8 y el identificador `choredesianas57-1`.

Cada archivo contiene una lista de nodos con los campos:

- `nombre`
- `estados`
- `padres`
- `cpt`

Cada fila CPT contiene `estadosPadres` y `probabilidades`, respetando el orden de los padres y estados registrados.

## Pruebas y resultados

- 118 pruebas unitarias exitosas.
- 0 pruebas fallidas.
- Compilación exitosa.

Ejemplos preparados para las pruebas integrales:

| Nodos | Consulta | Evidencia | P(si) | P(no) |
|---|---|---|---:|---:|
| 3 | mojado | Ninguna | 0.468000 | 0.532000 |
| 4 | D | A=si | 0.606000 | 0.394000 |
| 5 | E | A=si | 0.627200 | 0.372800 |
| 6 | F | A=si | 0.576000 | 0.424000 |
| 10 | J | A=si | 0.505039 | 0.494961 |

Los valores anteriores corresponden a resultados matemáticos de referencia.

## Estado del proyecto
- Implementación de redes bayesianas mediante eliminación de variables.
- Consultas individuales y conjuntas con evidencia.
- Importación y exportación de archivos JSON.
- Implementación de Forward, Backward y Gamma.
- Implementación preliminar de Viterbi sin interfaz gráfica.
- Baum-Welch pendiente de implementación.
- Compilación y ejecución de pruebas unitarias exitosas.



## Modelos ocultos de Markov (HMM)

La aplicación incorpora un menú principal para acceder a los siguientes módulos:

- Redes bayesianas: eliminación de variables.
- Forward-Backward: evaluación de secuencias.
- Viterbi: pendiente de implementación.
- Baum-Welch: pendiente de implementación.

El módulo Forward-Backward permite introducir estados ocultos, observaciones, matrices de transición y emisión, distribución inicial y secuencias de observaciones.

Presenta las matrices alfa y beta, así como la probabilidad final calculada por ambos algoritmos.

## Pruebas HMM

Se incorporaron 10 pruebas unitarias para comprobar los algoritmos Forward y Backward y la validación de datos.

Resultado matemático de referencia del ejemplo incluido:

- Forward: 0.033612.
- Backward: 0.033612.


## Estado de los algoritmos

- Eliminación de variables: implementado con interfaz gráfica.
- Forward-Backward: implementado con interfaz gráfica.
- Gamma: cálculo de probabilidades posteriores por tiempo.
- Viterbi: implementación preliminar en código fuente, sin interfaz gráfica ni validación específica.
- Baum-Welch: pendiente de implementación.


## Autor

Juan Carlos Mora Torres.

Responsable del análisis, diseño, programación, pruebas y documentación del proyecto.
