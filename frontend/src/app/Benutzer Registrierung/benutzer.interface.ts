export enum Role {
  REGULAR= 'REGULAR',
  ADMIN = 'ADMIN'
}


export enum Gender {
  MALE = 'männlich',
  FEMALE = 'weiblich',
  DIVERS = 'divers'
}

export enum Status {
  OFFLINE = "OFFLINE",
  ONLINE = "ONLINE"
}

export interface RegistrationRequest {
  username: string;
  email: string;
  password: string;
  role: Role;
  firstName: string;
  lastName: string;
  height: number | null;  // Höhe kann nun null sein
  weight: number | null;  // Gewicht kann nun null sein
  gender: Gender | null;  // Geschlecht kann nun null sein
  birthday: Date | null;  // Geburtstag kann nun null sein
  status: Status;
}
