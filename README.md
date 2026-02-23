# Chat Application (Client-Server) 
Projekat razvijen u okviru Java Socket Programming vežbi Distribuirane mreze i sistemi

## 📌 Opis
Ovo je  **chat aplikacija** zasnovana na **Java Socket** komunikaciji.  
Projekat je podeljen u tri modula:
- **common** → sadrži DTO klase (`Message`, `User`, `ChatRoom`) koje se koriste za razmenu podataka.
- **chat-server** → implementira server (`ChatServer`, `ClientHandler`) koji upravlja klijentima i porukama.
- **chat-client** → implementira klijenta (`ChatClient`) koji se povezuje na server i šalje/primа poruke.

---

## 📌 Pokretanje

### Server
1. Build projekta:
   ```bash
   mvn clean install

2. Pokreni server:
cd chat-server/target
java -cp chat-server-1.0-SNAPSHOT.jar org.chat.server.ChatServer

3. Server će se podići na portu 12345 i čekati klijente.



Klijent
1. Uđi u folder:
cd chat-client/target

2. Pokreni klijenta:
java -cp chat-client-1.0-SNAPSHOT.jar org.chat.client.ChatClient

3. Klijent će tražiti username prilikom povezivanja.


Komanda				Primer						Opis
Broadcast			Zdravo svima!					Šalje poruku svim klijentima osim pošiljaoca.
Privatna poruka			/pm User2 Ćao, ovo je privatna poruka.		Šalje poruku samo jednom korisniku (User2).
Multicast			/mc User2,User3 Pozdrav grupi!			Šalje poruku grupi korisnika (User2 i User3).
Reply				/reply abc123 Odgovor na tvoju poruku.		Odgovara na poruku sa ID jem abc123.
Edit				/edit xyz789 Novi tekst poruke.			Menja sadržaj poruke sa ID jem xyz789.


Testiranje
Pokrenut server.

Pokrenuta dva ili više klijenata.

Svakom klijentu unesen različit username.

Testirane komande iz tabele.

#### Storage poruka

U ovoj implementaciji poruke se čuvaju **u memoriji na serveru** (lista objekata `Message`).  
Razlog za ovakav izbor je jednostavnost i fokus na socket/RPC komunikaciju, što je u skladu sa zahtevima domaćeg zadatka.  

📌 Prednosti:
- Brza implementacija i testiranje.
- Nema potrebe za dodatnom konfiguracijom baze.
- Dovoljno za demonstraciju funkcionalnosti (broadcast, privatne poruke, multicast, reply, edit, chat sobe).

📌 Ograničenja:
- Poruke se gube kada se server ugasi.
- Nema trajnog skladištenja istorije van runtime-a.

👉 Napomena: U realnoj produkciji, poruke bi se čuvale u bazi podataka (npr. PostgreSQL, MySQL) ili fajlu radi trajnosti.  
Za potrebe ovog domaćeg zadatka, memorijsko skladište je sasvim dovoljno i jasno pokazuje sve tražene funkcionalnosti.


##### RPC funkcionalnosti

Za upravljanje chat sobama i istorijom poruka implementiran je RPC servis.  
Korisnici koriste konzolne komande koje se interno mapiraju na RPC pozive prema serveru.

Dostupne komande:

- **Kreiranje sobe**
/create Room1    RPC poziv koji kreira novu chat sobu sa imenom `Room1`.

- **Lista soba**
/rooms		RPC poziv koji vraća listu svih postojećih chat soba.

- **Priključivanje sobi**
/join Room1	RPC poziv koji omogućava korisniku da se pridruži sobi `Room1`.  
		Kao odgovor, korisnik dobija poslednjih 10 poruka iz te sobe.


- **Istorija poruka (paginacija)**
/history Room1	RPC poziv koji vraća sledećih 10 starijih poruka iz sobe `Room1`.  
		Na ovaj način se realizuje paginacija istorije poruka.

Napomena:
- Nakon priključivanja sobi, sve nove poruke iz te sobe korisnik dobija u realnom vremenu preko socket kanala.
- Reply (`/reply msgId tekst`) i Edit (`/edit msgId noviTekst`) funkcionalnosti su dostupne i u okviru soba.










