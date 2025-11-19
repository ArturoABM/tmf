# TMF632 – Conectores POSTPAID / PREPAID (módulo infrastructure/in)

Este parche agrega las implementaciones reales de los puertos:

- `PostpaidConnectorPort` → `CustomerPostpaidConnectorClient`
- `PrepaidConnectorPort`  → `CustomerPrepaidConnectorClient`

ubicadas ahora en el módulo **infrastructure/in/party-management-api-rest**:

```text
infrastructure/in/party-management-api-rest/src/main/java/mx/att/digital/api/tmf632/connectors/
  ├─ CustomerPostpaidConnectorClient.java
  └─ CustomerPrepaidConnectorClient.java
```

De esta forma, los adaptadores HTTP (clients hacia los conectores legacy)
viven en el lado **infrastructure/in**, consistente con las otras APIs TMF.

Gracias a la configuración existente en `boot`:

```java
@ConditionalOnMissingBean(PostpaidConnectorPort.class)
@ConditionalOnMissingBean(PrepaidConnectorPort.class)
```

estas implementaciones sustituirán a los stubs de `ConnectorsStubConfig`
automáticamente, sin modificar el código de dominio ni los controladores.

## Propiedades y valores por defecto

### Postpaid

```properties
customer-postpaid-base-url=https://coremgmtdev.pre-prod.mx.att.com/customer-pospaid-connector
customer-postpaid-path=/v1/customer
customer-postpaid-username=ds
customer-postpaid-password=Pa55w0rd123
```

Local (WireMock):

```properties
$env:CUSTOMER_POSTPAID_BASE_URL="http://localhost:9090/customer-pospaid-connector"
$env:CUSTOMER_POSTPAID_USERNAME="admin"
$env:CUSTOMER_POSTPAID_PASSWORD="admin"
```

La llamada efectiva es:

```http
GET {base-url}{path}?customerid={id}
Authorization: Basic (username:password)
Accept: application/json
```

### Prepaid

```properties
customer_prepaid-base-url=https://coremgmtdev.pre-prod.mx.att.com/customer-prepaid-connector
customer_prepaid-path=/v1/customer
customer_prepaid-username=ds
customer_prepaid-password=Pa55w0rd123
```

Local (WireMock):

```properties
$env:CUSTOMER_PREPAID_BASE_URL="http://localhost:9090/customer-prepaid-connector"
$env:CUSTOMER_PREPAID_USERNAME="admin"
$env:CUSTOMER_PREPAID_PASSWORD="admin123"
```

La llamada efectiva es:

```http
GET {base-url}{path}?objectId={id}
Authorization: Basic (username:password)
Accept: application/json
```

## Cómo aplicar el parche

1. Descomprime este ZIP en la raíz del proyecto `ms-api-tmf632-party-mgt`.
   Debería quedar:

   ```text
   infrastructure/in/party-management-api-rest/src/main/java/mx/att/digital/api/tmf632/connectors/CustomerPostpaidConnectorClient.java
   infrastructure/in/party-management-api-rest/src/main/java/mx/att/digital/api/tmf632/connectors/CustomerPrepaidConnectorClient.java
   ```

2. Compila el proyecto (`mvn clean install`). El dominio y los puertos ya existen
   en el módulo `domain`, y Spring Boot detectará estos beans como implementaciones
   concretas de:

   - `mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort`
   - `mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort`

3. En entornos **locales**, configura las propiedades para apuntar a WireMock
   con las credenciales `admin/admin` (postpaid) y `admin/admin123` (prepaid).

4. En **pre-prod / AWS**, deja los defaults o sobrescribe con las URLs y
   credenciales oficiales proporcionadas por el equipo de integraciones.

Con esto, TMF632 consumirá ambos conectores legacy desde el módulo
infrastructure/in, alineado con la arquitectura hexagonal de las otras APIs.
