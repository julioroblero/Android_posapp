# Android_posapp
Aplicación Android tipo POS (Point of Sale) para gestionar ventas en una tienda física.



 	 
 
Manual de uso

<img width="292" height="604" alt="image" src="https://github.com/user-attachments/assets/90edcf6f-7fb2-4502-af7a-e6544498b349" />

Validación de credenciales
https://dummyjson.com/auth/login
user: emilys
pass: emilyspass


<img width="218" height="473" alt="image" src="https://github.com/user-attachments/assets/623a279a-3753-4eba-9664-39e3ced85997" />


Cerrar sesión vuelve a login
Nueva ventana redirige a 
“Gestión de Productos”
Manejo de sesión persistente, sino cierra sesión al iniciar nuevamente entra directo aquí.



<img width="181" height="377" alt="image" src="https://github.com/user-attachments/assets/26143f68-17d4-4c8f-a56e-10abd6676419" />

“Gestión de Productos”
https://dummyjson.com/products
Synced: sincronizado
Total: valor venta


<img width="200" height="381" alt="image" src="https://github.com/user-attachments/assets/492b923f-4bdc-449a-bc29-a9d566c94520" />

Selección de productos mediante check
Total venta = 44.97


<img width="195" height="381" alt="image" src="https://github.com/user-attachments/assets/a9cfb560-d0e3-4f16-9782-7d253a27edbe" />

Guardar: los datos se guardaron en SQLite
Pending: Datos no sincronizados.


<img width="179" height="381" alt="image" src="https://github.com/user-attachments/assets/83b144dd-1a61-4da5-bf54-d69edc9364b5" />

Enviar: los datos se guardaron en base Firebase
Se imprime documento venta validado con Realtime Database

Bases SQLite y Firebase sincronizados.


Arquitectura utilizada

1 Tipo de arquitectura
El sistema utiliza una arquitectura en capas basada en Repository Pattern, común en aplicaciones Android empresariales.
Modelo general:

<img width="490" height="409" alt="image" src="https://github.com/user-attachments/assets/e779d25d-b392-46fb-852e-78d44e36d884" />


Esta arquitectura permite:
•	Separar responsabilidades
•	Facilitar mantenimiento
•	Escalar el sistema POS
•	Integrar hardware (impresoras POS)
________________________________________
2 Capas del sistema
2.1 UI Layer (Presentación)
Responsable de mostrar información al usuario.
Funciones:
•	mostrar ventas
•	mostrar factura
•	botón volver
•	interacción con usuario
Ejemplo implementado:
📁 app/src/main/java/com/jroblero/posapp/view/print/PrintSaleActivity.java
Responsabilidad:
Mostrar ticket de venta
Llamar al repositorio
Mostrar resultado en pantalla
________________________________________
2.2 Controller / Activity Layer
Controla el flujo de la aplicación.
Ejemplo:
FirebaseCommandListener
Función:
Recibir comando desde Firebase
Disparar impresión de venta
Abrir PrintSaleActivity
Flujo:
Firebase
   ↓
FirebaseCommandListener
   ↓
PrintSaleActivity
________________________________________
2.3 Repository Layer
Encapsula el acceso a datos.
Archivo:
app/src/main/java/com/jroblero/posapp/data/repository/SaleRepository.java
Funciones:
getLastSale()
getSaleById()
getSaleItems()
 
Ventajas:
•	aislar SQLite
•	evitar SQL en Activities
•	reutilizar consultas
________________________________________
2.4 Data Layer
Capa de persistencia.

Utiliza:
SQLite

<img width="323" height="539" alt="image" src="https://github.com/user-attachments/assets/f86ff295-d5c4-41d6-a458-67de7d9eb61d" />


Relación:
sales 1 --- N sale_detail
________________________________________
2.5 Model Layer
Define las entidades del sistema.
📁 app/src/main/java/com/jroblero/posapp/data/model
 
<img width="322" height="437" alt="image" src="https://github.com/user-attachments/assets/969117e0-8c87-4ba8-ae81-02123fba0d8b" />


________________________________________
2.6 Service Layer
Servicios del sistema.
Ejemplo implementado:
PrinterManager
📁 app/src/main/java/com/jroblero/posapp/print/PrinterManager.java
Responsabilidad:
Generar ticket
Preparar formato de impresión
Integración futura con impresora POS
________________________________________
3 Flujo completo de impresión POS

<img width="405" height="485" alt="image" src="https://github.com/user-attachments/assets/b16b6e29-cb2b-4bf9-bc09-f4e885f073eb" />


________________________________________
4 Patrón de diseño utilizado
Patrones presentes en el sistema:

<img width="731" height="334" alt="image" src="https://github.com/user-attachments/assets/8c881360-750e-4b16-a013-994e0f8456ff" />


________________________________________
5 Ventajas de la arquitectura

<img width="413" height="196" alt="image" src="https://github.com/user-attachments/assets/5b844c37-00e2-460b-829e-115ae2da8997" />

________________________________________
6 Posibles mejoras futuras
Arquitectura puede evolucionar a:
MVVM
Activity
   ↓
ViewModel
   ↓
Repository
   ↓
DataSource
 
Con:
LiveData
Room
Coroutines
________________________________________

<img width="555" height="555" alt="image" src="https://github.com/user-attachments/assets/8b4a504b-2c78-4a11-b009-393ba9fbdeee" />

________________________________________


<img width="1060" height="512" alt="image" src="https://github.com/user-attachments/assets/40f80251-430c-457f-b5bf-082bd8b0ad24" />



Decisiones técnicas

1 Plataforma de desarrollo
Decisión
Utilizar Android nativo con Java.
Justificación
•	Compatibilidad con terminales POS Android
•	Acceso directo a hardware (Bluetooth, impresoras, USB)
•	Mejor rendimiento que frameworks híbridos
•	Amplio soporte de bibliotecas Android
Alternativas evaluadas
<img width="930" height="267" alt="image" src="https://github.com/user-attachments/assets/d8b99294-cb42-4a39-aa4d-c207d9d72ce5" />

2 Base de datos local
Decisión
Uso de SQLite local.
Justificación
•	Persistencia de ventas offline
•	Integrado en Android
•	Bajo consumo de recursos
•	Ideal para terminales POS
Esquema implementado
 
Tabla sales
id
total
status
created_at
nombre_usuario
firebase_synced
Tabla sale_detail
id
sale_id
product_id
quantity
price
Relación:
sales 1 --- N sale_detail
Alternativas evaluadas
<img width="983" height="267" alt="image" src="https://github.com/user-attachments/assets/bed03264-1637-4c33-bb79-af76771150fe" />

3 Sincronización remota
Decisión
Uso de Firebase Realtime Database.
Justificación
•	Comunicación en tiempo real
•	Fácil integración con Android
•	Permite enviar comandos remotos
•	Baja latencia
Uso principal:
Disparar impresión de última venta
Ejemplo:
PRINT_LAST_SALE = true
Alternativas evaluadas
<img width="964" height="272" alt="image" src="https://github.com/user-attachments/assets/5f8ca665-efe0-420a-bfc0-ae1eb3edab09" />


4 Arquitectura del software
Decisión
Arquitectura en capas con Repository Pattern.
Estructura:
UI
Controller
Repository
Data
Services
Justificación
•	Separación de responsabilidades
•	Código mantenible
•	Facilita pruebas
•	Permite cambiar fuentes de datos
________________________________________
 
5 Gestión de acceso a datos
Decisión
Crear SaleRepository para centralizar consultas.
Funciones implementadas:
getLastSale()
getSaleById()
getSaleItems()
Beneficios
•	Evitar SQL dentro de Activities
•	Reutilización de consultas
•	Facilitar mantenimiento
________________________________________
6 Modelado de entidades
Decisión
Definir modelos simples:
Sale
SaleItem
Ejemplo:
Sale
 ├─ id
 ├─ total
 └─ List<SaleItem>

SaleItem
 ├─ product_id
 ├─ quantity
 └─ price
Justificación
•	Representación clara del dominio
•	Facilita transporte de datos entre capas
________________________________________
7 Manejo de impresión POS
Decisión
Crear un servicio dedicado:
PrinterManager
Responsabilidades:
generarTicket()
printReceipt()
Justificación
•	Separar lógica de impresión
•	Permitir integración futura con:
Bluetooth POS
USB POS
Sunmi Printer SDK
ESC/POS
________________________________________
8 Manejo de hilos
Decisión
Evitar operaciones pesadas en UI Thread.
Ejemplo:
Cargar venta desde SQLite
Generar ticket
Justificación
Previene:
ANR (Application Not Responding)
bloqueo de interfaz
________________________________________

 <img width="550" height="621" alt="image" src="https://github.com/user-attachments/assets/f7accc67-2194-44d5-baae-ac473a31e2fa" />

________________________________________
🔟 Manejo de errores
Se implementó manejo de errores en:
SQLite queries
Cursor
Impresión
Firebase commands
Ejemplo:
try / catch
cursor.close()
validación null
Beneficio
Mayor estabilidad de la aplicación POS.
________________________________________
 
<img width="523" height="673" alt="image" src="https://github.com/user-attachments/assets/f879a62a-e98e-4b90-9d2c-486412ac6388" />

________________________________________
12 Estrategia offline-first
El sistema fue diseñado con enfoque:
Offline First
Flujo:
Venta se guarda en SQLite
firebase_synced = 0
↓
Proceso de sincronización
↓
Firebase
↓
firebase_synced = 1
Ventaja
El POS funciona sin internet.
________________________________________

<img width="1046" height="580" alt="image" src="https://github.com/user-attachments/assets/eba4acc0-a313-4f24-9652-506f5690002c" />





















