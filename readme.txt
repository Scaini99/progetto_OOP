Per lo sviluppo di questo progetto ho deciso di attenermi il più possibile alla consegna, senza implementare eccessivamente possibili casi di utilizzo o aggiustamenti eccessivi, 
come la quantità di ruote sterzanti, la tipologia di trazione, il tipo di motore e le ruote frenanti, ho aggiunto però un sistema di gestione del carburante basato su delle 
tacche, in modo da evitare di avere un serbatoio sempre pieno o di dover azzerare dopo ogni singola azione il livello di benzina, ho tenuto conto del fatto che un veicolo
potrebbe consumare mediamente più di un altro, aggiustando la quantità di ticks che l'azione eseguita dal veicolo consuma, non ho tenuto conto dell'aumento di prestazioni 
dovuto al carburante premium, mantenendo sempre lo stesso consumo di tacche, seguendo lo stesso ragionamento ho assegnato a ogni veicolo un serbatoio diverso.
Ho preso delle decisioni ponderate sui limiti di alcune azioni:
- il raggio massimo di sterzata sarà 40°
- a ogni sessione viene creata una lista di lavoro nuova, se si desidera riutilizzare una lista vuota, va reintegrata con il comando corretto
- non ce salvataggio automatico, se si desidera salvare la sessione, va salvato l'ambiente di lavoro con il comando specifico, altrimenti verrà cancellato tutto
- le sessioni ho deciso di salvarle in json perche i dati mantengono le loro proprietà ed è più faciele reintegrare i dati in caso di riutilizzo della sessione di lavoro
- il carburante viene misurato dopo ogni accelerata, questo perche se avessi il serbatoio a 0 con una velocità di 60 e dovessi rifornire il veicolo al momento giusto, continuando ad accelerare, 
    raggiungerei velocità infinite. All'inizio di ogni accelerazione viene sempre controllato il carburante in modo che l'utente sappia subito se ha finito o no le azioni disponibili, senza dovere
    eseguire un'altra accelerazione per scoprirlo.
- mi sono preso la libertà di provare a creare una interfaccia terminale molto semplice per testare il funzionamento (Program.java).

è stato richiesto di inserire delle chiamate API per simulare il funzionamento e la manovra della macchina, di seguito andrò a inserire delle chiamate API per le azioni richieste
nell'esercizio:

--Manipolazione della macchina in oggetto

- Get api/car/type : public static String getType(Car car)

- Get api/car/direction : public static double getDirection(Car car)

- Get api/car/speed : public static int getSpeed(Car car)

-Post api/car/horn : public static String getHornSound(Car car)

- Post api/car/accelerate: public static void accelerate(Car car)
                            i vincoli sono che se il carburante è insufficiente o assente, la velocità viene azzerata per
                             permettere il rifornimento, tutto viene controllato da IsEmpty
                          
- Post api/car/brake :  public static void brake(Car car)
                        gestico come eccezzione il decremento della velocità sotto zero, il freno non dovrebbe
                        permettere di andare in retromarcia, quindi in caso la velocità sia negativa, vado ad azzerare tutto

- Post api/car/steer : public static void steer(Car car, String direction, int degrees)
                        Viene applicato un limite meccanico reale di 40 gradi per simulare il raggio massimo di sterzata di un veicolo comune.
                         Il calcolo lavora in modulo 360 per simulare la rotazione della bussola.

- Post api/car/fillTank :  public static void fillWith(Car car, FuelType fuelType)
                            per questo non ho pensato a eccezzioni, che il serbatoio sia pieno a metà o vuoto, il programma mi ritornerà che 
                            il serbatoio è pieno adesso, in caso io vada a riempirlo con un carburante diverso, il servatoio viene trattato
                            come se fosse stato svuotato e riempito con il carburante scelto.

--Manipolazione delle liste

- Post api/sim/save : public static void saveCarList(String file)   
                    Utilizza il formato JSON per garantire la separazione delle responsabilità. JSON mantiene la gerarchia degli oggetti (Engine, Tank, SteeringWheel)
                     preservando i tipi di dato per riutilizzi futuri.

- Post api/sim/load : public static void reuseOldList(String file)   
                    Genera FileNotFoundException se il file richiesto non esiste su disco.

- Post api/sim/new : public static void createNewEmptyList()
                    non ho inserito eccezioni, viene semplicemente creata una nuova lista

- Delete api/sim/kill : public static void killSession()  
                        nessuna eccezione, se viene richiamato il comando, viene eseguito

-- Manipolazione delle auto nel garage

- Get api/sim/carlist :  public static List<String> getCarsID()
 
- Get api/garage/oldcar/{identificativo} : public static Car oldCar( String idSalvataggio, Car autoCorrente, String identificativo)
                                            recupero l'auto con lo stato in cui è stata salvataggio

- Post api/garage/change : public static Car changeCar(Car currentCar, String ID)

nel codice sono stati integrati alcuni commenti per specificare le scelte fatte, sopra le funzioni richieste sono state inserite le descrizioni assegnate nell'esercizio
Vi ringrazio per l'attenzione, Buona giornata.



Versione Java (17 o superiore, con Maven). Avvio dalla cartella del progetto:
    mvn compile exec:java
