
export enum Role {
  REGULAR = 'Benutzer',
  ADMIN = 'Admin'
}

export enum Gender {
  MALE = 'männlich',
  FEMALE = 'weiblich',
  DIVERS = 'divers'
}


export interface RegistrationRequest {
  username: string;
  email: string;
  password: string;
  role: Role;
  firstName: string;
  lastName: string;
  height: number;  // Falls das Backend height als String erwartet, sonst number verwenden
  weight: number;  // Falls das Backend weight als String erwartet, sonst number verwenden
  gender: Gender;
  birthday: Date;
}
