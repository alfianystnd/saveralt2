<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('network_reports', function (Blueprint $table) {
            $table->id();
            $table->unsignedBigInteger('company_id')->nullable();
            $table->unsignedBigInteger('device_id')->nullable();
            $table->unsignedBigInteger('employee_id')->nullable();
            $table->unsignedBigInteger('user_id')->nullable();
            $table->string('mac_address', 50);
            $table->string('network_type', 50);
            $table->boolean('is_metered');
            $table->double('downlink_mbps', 8, 3);
            $table->double('uplink_mbps', 8, 3);
            $table->unsignedInteger('rtt_ms');
            $table->unsignedTinyInteger('device_signal_level');
            $table->timestamp('device_time')->nullable();
            $table->timestamp('reported_at')->useCurrent();
            $table->timestamps();

            $table->index(['company_id', 'mac_address']);
            $table->index(['mac_address']);
            $table->index(['device_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('network_reports');
    }
};
