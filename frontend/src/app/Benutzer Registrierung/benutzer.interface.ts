export enum Role {
  REGULAR = 'REGULAR',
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
  height: number;
  weight: number;
  gender: Gender;
  birthday: Date;
  status: Status;
}
