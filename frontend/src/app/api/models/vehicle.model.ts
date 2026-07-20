export interface Vehicle {
  readonly vehicleId: string;
  readonly fleetCode: string;
  readonly passengerCapacity: number;
  readonly active: boolean;
  readonly registeredAt: string;

  readonly latestRiskScore?: number;
  readonly latestRiskLevel?: 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL';
  readonly lastMeasurementAt?: string;
  readonly latitude?: number;
  readonly longitude?: number;
}
