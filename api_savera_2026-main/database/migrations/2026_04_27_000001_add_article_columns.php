<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::table('articles', function (Blueprint $table) {
            // Add missing columns if they don't exist
            if (!Schema::hasColumn('articles', 'image_url')) {
                $table->string('image_url')->nullable()->after('image');
            }
            if (!Schema::hasColumn('articles', 'category')) {
                $table->string('category')->nullable()->after('type');
            }
            if (!Schema::hasColumn('articles', 'author')) {
                $table->string('author')->default('Admin')->after('content');
            }
            if (!Schema::hasColumn('articles', 'published_date')) {
                $table->string('published_date')->nullable()->after('link');
            }
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('articles', function (Blueprint $table) {
            if (Schema::hasColumn('articles', 'image_url')) {
                $table->dropColumn('image_url');
            }
            if (Schema::hasColumn('articles', 'category')) {
                $table->dropColumn('category');
            }
            if (Schema::hasColumn('articles', 'author')) {
                $table->dropColumn('author');
            }
            if (Schema::hasColumn('articles', 'published_date')) {
                $table->dropColumn('published_date');
            }
        });
    }
};
