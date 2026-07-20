import { Vehicle } from '../../api/models';

const RISK_LEVELS: readonly Vehicle['latestRiskLevel'][] = ['LOW', 'LOW', 'MODERATE', 'HIGH', 'CRITICAL'];

export function mockVehicles(): readonly Vehicle[] {
  return Array.from({ length: 12 }, (_, index) => {
    const vehicleId = `V-${27000 + index}`;
    return {
      vehicleId,
      fleetCode: index % 3 === 0 ? 'METRO-A' : index % 3 === 1 ? 'METRO-B' : 'METRO-C',
      passengerCapacity: 80 + (index % 4) * 10,
      active: index !== 7,
      registeredAt: new Date(Date.now() - (365 - index * 10) * 86_400_000).toISOString(),
      latestRiskScore: Math.round((0.1 + (index % 5) * 0.18) * 100) / 100,
      latestRiskLevel: RISK_LEVELS[index % RISK_LEVELS.length],
      lastMeasurementAt: new Date(Date.now() - index * 60_000).toISOString(),
      latitude: 41.015 + (index % 6) * 0.01 - 0.03,
      longitude: 28.979 + (index % 5) * 0.012 - 0.03,
    };
  });
}

export function mockVehicle(vehicleId: string): Vehicle {
  return (
    mockVehicles().find((vehicle) => vehicle.vehicleId === vehicleId) ?? {
      vehicleId,
      fleetCode: 'METRO-A',
      passengerCapacity: 90,
      active: true,
      registeredAt: new Date().toISOString(),
      latestRiskScore: 0.2,
      latestRiskLevel: 'LOW',
      lastMeasurementAt: new Date().toISOString(),
      latitude: 41.015,
      longitude: 28.979,
    }
  );
}
