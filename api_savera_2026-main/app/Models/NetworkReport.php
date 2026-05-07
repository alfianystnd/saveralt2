<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use App\Traits\Blameable;

class NetworkReport extends Model
{
    use HasFactory, Blameable;

    protected $fillable = [
        'company_id',
        'device_id',
        'employee_id',
        'user_id',
        'mac_address',
        'network_type',
        'is_metered',
        'downlink_mbps',
        'uplink_mbps',
        'rtt_ms',
        'device_signal_level',
        'device_time',
        'reported_at',
    ];

    protected $casts = [
        'is_metered' => 'boolean',
        'downlink_mbps' => 'float',
        'uplink_mbps' => 'float',
        'rtt_ms' => 'integer',
        'device_signal_level' => 'integer',
        'reported_at' => 'datetime',
    ];
}
