export interface Session {
  id?: number;
  name: string;
  description: string;
  date: string;
  teacher_id: number;
  users: number[];
  createdAt?: string;
  updatedAt?: string;
}
