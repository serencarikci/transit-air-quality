export interface Vehicle {
  readonly vehicleId: string;
  readonly fleetCode: string;
  readonly passengerCapacity: number;
  readonly active: boolean;
  readonly registeredAt: string;
  /** Populated by analytics aggregation; absent until a risk score has been computed. */
  readonly latestRiskScore?: number;
  readonly latestRiskLevel?: 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL';
  readonly lastMeasurementAt?: string;
  readonly latitude?: number;
  readonly longitude?: number;
}
