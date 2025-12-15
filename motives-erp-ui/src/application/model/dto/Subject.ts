export default interface Subject {
  principal?: any;
  userId?: string;
  nickName?: string;
  authorities?: string[];
  createAt?: string;
  anonymous?: boolean;
}

