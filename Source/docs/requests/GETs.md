# GET Requests & Responses — TMF632 Party Management

## Individual
```bash
curl -s -X GET "http://localhost:16632/tmf-api/partyManagement/v5/individual/12345?segment=both" -H "accept: application/json;charset=utf-8"
```
**200 OK (ejemplo):**
```json
{
  "id": "12345",
  "@type": "Individual",
  "@baseType": "Party",
  "name": "Juan Pérez",
  "status": "active",
  "contactMedium": [
    {
      "type": "phone",
      "preferred": true,
      "medium": {
        "number": "+52-55-5555-0000"
      }
    },
    {
      "type": "email",
      "preferred": false,
      "medium": {
        "emailAddress": "juan.perez@example.com"
      }
    }
  ],
  "characteristic": [
    {
      "name": "platform",
      "value": "amdocs",
      "valueType": "string"
    }
  ]
}
```

## Organization
```bash
curl -s -X GET "http://localhost:16632/tmf-api/partyManagement/v5/organization/ACME-001?segment=prepaid" -H "accept: application/json;charset=utf-8"
```
**200 OK (ejemplo):**
```json
{
  "id": "ACME-001",
  "@type": "Organization",
  "@baseType": "Party",
  "isLegalEntity": true,
  "name": "ACME S.A. de C.V.",
  "status": "active",
  "contactMedium": [
    {
      "type": "email",
      "preferred": true,
      "medium": {
        "emailAddress": "contacto@acme.com"
      }
    }
  ],
  "characteristic": [
    {
      "name": "platform",
      "value": "matrixx",
      "valueType": "string"
    }
  ]
}
```
