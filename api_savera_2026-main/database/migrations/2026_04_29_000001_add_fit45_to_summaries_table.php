<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('summaries', function (Blueprint $table) {
            $table->unsignedTinyInteger('is_fit4')->nullable()->after('is_fit3');
            $table->unsignedTinyInteger('is_fit5')->nullable()->after('is_fit4');
        });
    }

    public function down(): void
    {
        Schema::table('summaries', function (Blueprint $table) {
            $table->dropColumn(['is_fit4', 'is_fit5']);
        });
    }
};
