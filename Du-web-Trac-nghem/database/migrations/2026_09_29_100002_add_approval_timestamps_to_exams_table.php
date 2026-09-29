<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     *
     * @return void
     */
    public function up()
    {
        Schema::table('exams', function (Blueprint $table) {
            if (!Schema::hasColumn('exams', 'submitted_at')) {
                $table->dateTime('submitted_at')->nullable()->after('status');
            }
            if (!Schema::hasColumn('exams', 'approved_at')) {
                $table->dateTime('approved_at')->nullable()->after('submitted_at');
            }
            if (!Schema::hasColumn('exams', 'approved_by')) {
                $table->foreignId('approved_by')->nullable()->after('approved_at')->constrained('users')->nullOnDelete();
            }
        });
    }

    /**
     * Reverse the migrations.
     *
     * @return void
     */
    public function down()
    {
        Schema::table('exams', function (Blueprint $table) {
            if (Schema::hasColumn('exams', 'approved_by')) {
                $table->dropForeign(['approved_by']);
                $table->dropColumn('approved_by');
            }
            if (Schema::hasColumn('exams', 'approved_at')) {
                $table->dropColumn('approved_at');
            }
            if (Schema::hasColumn('exams', 'submitted_at')) {
                $table->dropColumn('submitted_at');
            }
        });
    }
};
