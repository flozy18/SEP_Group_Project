
export enum Role {
  REGULAR = 'Benutzer',
  ADMIN = 'Admin'
}


export interface RegistrationRequest {
  username: string;
  email: string;
  password: string;
  role: Role;
  firstname: string;
  lastname: string;
}
