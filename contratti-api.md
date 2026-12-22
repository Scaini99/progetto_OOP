# Contratti API – Simulatore auto

Contratti REST proposti. Il progetto attuale è un programma da terminale e non espone ancora queste API.

## Convenzioni

- Base URL: `/api/v1`. Corpo di richieste e risposte in JSON (`application/json`).
- Percorsi con sostantivi, minuscoli; campi in camelCase; enum in MAIUSCOLO.
- GET legge senza modificare, POST esegue un'azione, PUT sostituisce, DELETE elimina.

## Modelli

`Car`
```json
{
  "id": "5b4cc315-b08f-4a3e-a4e9-25ef32561cf6",
  "type": "COMPACT",
  "horn": "HORN",
  "currentSpeed": 0,
  "direction": 0,
  "tank": { "currentFuel": "REGULAR", "fuelTicks": 15, "maxFuelTicks": 15 }
}
```
- `type`: `COMPACT`, `SPORT`, `SUV`, `TRUCK`
- `horn`: `HORN`, `TRUMPET`
- `currentFuel`: `REGULAR`, `PREMIUM_95_OCTANE` oppure `null`

`Error`
```json
{ "status": 400, "code": "INVALID_DEGREES", "message": "Impossibile sterzare oltre 40 gradi." }
```

## Auto corrente

| Metodo e percorso | Richiesta | Risposta 200 | Errori | Metodo Java |
|---|---|---|---|---|
| `GET /car` | – | `Car` | – | – |
| `GET /car/type` | – | `{"type":"SUV"}` | – | `getType` |
| `GET /car/speed` | – | `{"speed":20}` | – | `getSpeed` |
| `GET /car/direction` | – | `{"direction":340}` | – | `getDirection` |
| `GET /car/horn` | – | `{"sound":"Beep!"}` | – | `getHornSound` |
| `POST /car/accelerate` | – | `{"outcome":"ACCELERATED","car":Car}` | – | `accelerate` |
| `POST /car/brake` | – | `Car` | – | `brake` |
| `POST /car/steer` | `{"direction":"LEFT","degrees":20}` | `Car` | 400 | `steer` |
| `PUT /car/fuel` | `{"fuelType":"REGULAR"}` | `Car` | 400 | `fillWith` |
| `POST /car/change` | `{"saveAs":"AutoA"}` | nuova `Car` | 400 | `changeCar` |

Regole:
- `degrees` è un intero tra 0 e 40; `direction` è `LEFT` o `RIGHT`.
- `outcome` può essere `ACCELERATED`, `NO_FUEL`, `INSUFFICIENT_FUEL` o `FUEL_EXHAUSTED`. Negli ultimi tre casi la velocità viene azzerata.
- La frenata non porta mai la velocità sotto zero.

## Garage

| Metodo e percorso | Richiesta | Risposta | Errori | Metodo Java |
|---|---|---|---|---|
| `GET /garage/cars` | – | 200 `{"ids":["AutoA"]}` | – | `getCarsID` |
| `POST /garage/cars/{id}/retrieve` | `{"saveCurrentAs":"AutoB"}` | 200 `Car` recuperata | 400, 404 | `oldCar` |
| `DELETE /garage/cars` | – | 204 | – | `createNewEmptyList` |
| `POST /garage/save` | `{"fileName":"memoria.json"}` | 204 | 400, 500 | `saveCarList` |
| `POST /garage/load` | `{"fileName":"memoria.json"}` | 200 `{"ids":[...]}` | 400, 404, 500 | `reuseOldList` |

## Sessione

| Metodo e percorso | Risposta | Metodo Java |
|---|---|---|
| `DELETE /session` | 204 | `killSession` |

## Note per l'implementazione

- `accelerate` oggi stampa l'esito a video: per rispettare il contratto deve restituirlo.
- `fileName` va validato (solo il nome, senza percorsi) e i file salvati in una cartella dedicata.
- In un server, `killSession` deve azzerare la sessione senza chiamare `System.exit`.
