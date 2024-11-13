export interface TwoFactorRequest {
  username: string;             // Benutzername des Benutzers
  securityCode:string;
  supersecurityCode:string;// Der vom Benutzer eingegebene Verifizierungscode
}

