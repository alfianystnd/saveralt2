<?php

namespace Tests\Feature;

use App\Models\Company;
use App\Models\Device;
use App\Models\Employee;
use App\Models\User;
use App\Support\MobileIngestRuntime;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class NetworkMonitoringTest extends TestCase
{
    use RefreshDatabase;

    protected function setUp(): void
    {
        parent::setUp();

        Carbon::setTestNow('2026-04-30 12:00:00');
    }

    public function test_network_status_requires_mac_header(): void
    {
        [$user, $company, $device, $employee] = $this->createApiFixtures();
        Sanctum::actingAs($user);

        $this->withHeaders($this->apiHeaders())
            ->getJson('/api/network-status')
            ->assertStatus(404)
            ->assertJson(['message' => 'Mac address not found.']);
    }

    public function test_network_report_stores_user_network_metrics(): void
    {
        [$user, $company, $device, $employee] = $this->createApiFixtures();
        Sanctum::actingAs($user);

        $payload = [
            'mac_address' => $device->mac_address,
            'network_type' => 'wifi',
            'is_metered' => false,
            'downlink_mbps' => 42.5,
            'uplink_mbps' => 12.3,
            'rtt_ms' => 68,
            'device_signal_level' => 4,
            'device_time' => '2026-04-30 12:00:00',
        ];

        $this->withHeaders($this->apiHeaders())
            ->postJson('/api/network-report', $payload)
            ->assertStatus(201)
            ->assertJson(['message' => 'Successfully created']);

        $this->assertDatabaseHas('network_reports', [
            'mac_address' => $device->mac_address,
            'network_type' => 'wifi',
            'downlink_mbps' => 42.5,
            'uplink_mbps' => 12.3,
            'rtt_ms' => 68,
            'device_signal_level' => 4,
        ]);
    }

    private function apiHeaders(): array
    {
        return [
            'company' => 'TEST',
        ];
    }

    private function createApiFixtures(): array
    {
        $company = Company::factory()->create(['code' => 'TEST']);
        $user = User::factory()->create();
        $device = Device::factory()->create(['company_id' => $company->id, 'mac_address' => 'AA:BB:CC:DD:EE:FF']);
        $employee = Employee::factory()->create(['company_id' => $company->id, 'device_id' => $device->id, 'user_id' => $user->id]);

        return [$user, $company, $device, $employee];
    }
}
