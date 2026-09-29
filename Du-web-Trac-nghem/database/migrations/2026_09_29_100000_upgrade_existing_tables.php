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
        // 1. Upgrade users table
        Schema::table('users', function (Blueprint $table) {
            if (!Schema::hasColumn('users', 'code')) {
                $table->string('code')->nullable()->unique()->after('id');
            }
            if (!Schema::hasColumn('users', 'faculty_id')) {
                $table->foreignId('faculty_id')->nullable()->after('role')->constrained('faculties')->nullOnDelete();
            }
            if (!Schema::hasColumn('users', 'phone')) {
                $table->string('phone')->nullable()->after('email');
            }
        });

        // 2. Upgrade questions table
        Schema::table('questions', function (Blueprint $table) {
            if (!Schema::hasColumn('questions', 'image')) {
                $table->string('image')->nullable()->after('content');
            }
            if (!Schema::hasColumn('questions', 'explanation')) {
                $table->text('explanation')->nullable()->after('image');
            }
            if (!Schema::hasColumn('questions', 'status')) {
                $table->string('status')->default('active')->after('difficulty');
            }
        });

        // 3. Upgrade exams (đề thi) table
        Schema::table('exams', function (Blueprint $table) {
            if (!Schema::hasColumn('exams', 'code')) {
                $table->string('code')->nullable()->after('title');
            }
            if (!Schema::hasColumn('exams', 'status')) {
                $table->string('status')->default('DRAFT')->after('attempts_allowed'); 
                // DRAFT, SUBMITTED, REVIEWING, NEED_REVISION, APPROVED, REJECTED
            }
            if (!Schema::hasColumn('exams', 'review_feedback')) {
                $table->text('review_feedback')->nullable()->after('status');
            }
            if (!Schema::hasColumn('exams', 'total_points')) {
                $table->float('total_points')->default(10.0)->after('review_feedback');
            }
            if (!Schema::hasColumn('exams', 'is_practice')) {
                $table->boolean('is_practice')->default(false)->after('total_points');
            }
            if (!Schema::hasColumn('exams', 'version')) {
                $table->integer('version')->default(1)->after('is_practice');
            }
        });

        // 4. Upgrade exam_attempts table
        Schema::table('exam_attempts', function (Blueprint $table) {
            if (!Schema::hasColumn('exam_attempts', 'exam_session_id')) {
                $table->unsignedBigInteger('exam_session_id')->nullable()->after('exam_id');
            }
            if (!Schema::hasColumn('exam_attempts', 'exam_room_id')) {
                $table->unsignedBigInteger('exam_room_id')->nullable()->after('exam_session_id');
            }
            if (!Schema::hasColumn('exam_attempts', 'is_published')) {
                $table->boolean('is_published')->default(false)->after('total_score');
            }
            if (!Schema::hasColumn('exam_attempts', 'client_ip')) {
                $table->string('client_ip')->nullable()->after('cheat_count');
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
        // Keep down safe
    }
};
