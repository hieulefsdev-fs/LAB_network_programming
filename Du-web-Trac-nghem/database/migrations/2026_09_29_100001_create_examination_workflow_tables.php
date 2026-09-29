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
        // 1. Kỳ thi (Examination Periods)
        Schema::create('examination_periods', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('academic_year'); // Ví dụ: 2026-2027
            $table->string('semester');      // Học kỳ 1, 2, hè
            $table->date('start_date')->nullable();
            $table->date('end_date')->nullable();
            $table->string('status')->default('upcoming'); // upcoming, ongoing, completed, closed
            $table->text('description')->nullable();
            $table->foreignId('created_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();
        });

        // 2. Phòng thi (Exam Rooms)
        Schema::create('exam_rooms', function (Blueprint $table) {
            $table->id();
            $table->string('code')->unique(); // P.301, LAB-02
            $table->string('name');
            $table->integer('capacity')->default(40);
            $table->string('location')->nullable(); // Nhà A2, Cơ sở 1
            $table->string('status')->default('available'); // available, maintenance, busy
            $table->timestamps();
        });

        // 3. Ca thi (Exam Sessions)
        Schema::create('exam_sessions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('examination_period_id')->constrained('examination_periods')->cascadeOnDelete();
            $table->foreignId('subject_id')->constrained('subjects')->cascadeOnDelete();
            $table->foreignId('exam_id')->nullable()->constrained('exams')->nullOnDelete(); // Gắn đề đã được duyệt
            $table->string('title'); // Ca 1 - Kỹ thuật xây dựng
            $table->date('session_date');
            $table->time('start_time');
            $table->time('end_time');
            $table->integer('duration_minutes')->default(60);
            $table->string('status')->default('SCHEDULED'); // SCHEDULED, OPEN, IN_PROGRESS, FINISHED, CANCELLED
            $table->boolean('is_scores_published')->default(false);
            $table->dateTime('published_at')->nullable();
            $table->foreignId('created_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();
        });

        // 4. Phòng thi cho Ca thi (Exam Session Rooms)
        Schema::create('exam_session_rooms', function (Blueprint $table) {
            $table->id();
            $table->foreignId('exam_session_id')->constrained('exam_sessions')->cascadeOnDelete();
            $table->foreignId('exam_room_id')->constrained('exam_rooms')->cascadeOnDelete();
            $table->integer('capacity')->default(40);
            $table->timestamps();
        });

        // 5. Thí sinh dự thi (Exam Candidates)
        Schema::create('exam_candidates', function (Blueprint $table) {
            $table->id();
            $table->foreignId('exam_session_id')->constrained('exam_sessions')->cascadeOnDelete();
            $table->foreignId('exam_room_id')->nullable()->constrained('exam_rooms')->nullOnDelete();
            $table->foreignId('student_id')->constrained('users')->cascadeOnDelete();
            $table->string('seat_number')->nullable();
            $table->string('check_in_status')->default('not_checked_in'); // not_checked_in, checked_in, absent, disqualified
            $table->dateTime('check_in_at')->nullable();
            $table->text('notes')->nullable();
            $table->timestamps();

            $table->unique(['exam_session_id', 'student_id']);
        });

        // 6. Phân công coi thi (Invigilator Assignments)
        Schema::create('invigilator_assignments', function (Blueprint $table) {
            $table->id();
            $table->foreignId('exam_session_id')->constrained('exam_sessions')->cascadeOnDelete();
            $table->foreignId('exam_room_id')->constrained('exam_rooms')->cascadeOnDelete();
            $table->foreignId('user_id')->constrained('users')->cascadeOnDelete();
            $table->string('role_type')->default('invigilator'); // invigilator, supervisor
            $table->foreignId('assigned_by')->nullable()->constrained('users')->nullOnDelete();
            $table->string('status')->default('assigned'); // assigned, confirmed, replaced
            $table->timestamps();
        });

        // 7. Biên bản sự cố phòng thi (Exam Incidents)
        Schema::create('exam_incidents', function (Blueprint $table) {
            $table->id();
            $table->foreignId('exam_session_id')->constrained('exam_sessions')->cascadeOnDelete();
            $table->foreignId('exam_room_id')->constrained('exam_rooms')->cascadeOnDelete();
            $table->foreignId('student_id')->nullable()->constrained('users')->nullOnDelete();
            $table->string('title');
            $table->text('description');
            $table->foreignId('reported_by')->constrained('users')->cascadeOnDelete();
            $table->string('status')->default('open'); // open, resolving, resolved
            $table->text('resolution_notes')->nullable();
            $table->timestamps();
        });

        // 8. Biên bản vi phạm quy chế thi (Exam Violations)
        Schema::create('exam_violations', function (Blueprint $table) {
            $table->id();
            $table->foreignId('exam_session_id')->constrained('exam_sessions')->cascadeOnDelete();
            $table->foreignId('exam_room_id')->constrained('exam_rooms')->cascadeOnDelete();
            $table->foreignId('student_id')->constrained('users')->cascadeOnDelete();
            $table->string('violation_type'); // Nhìn trộm, mang tài liệu, chuyển tab, thiết bị lạ
            $table->text('description');
            $table->string('penalty_applied')->default('warning'); // warning, deduct_50, disqualify
            $table->foreignId('reported_by')->constrained('users')->cascadeOnDelete();
            $table->timestamps();
        });

        // 9. Đơn phúc khảo (Regrade Requests)
        Schema::create('regrade_requests', function (Blueprint $table) {
            $table->id();
            $table->foreignId('student_id')->constrained('users')->cascadeOnDelete();
            $table->foreignId('exam_attempt_id')->constrained('exam_attempts')->cascadeOnDelete();
            $table->foreignId('subject_id')->constrained('subjects')->cascadeOnDelete();
            $table->text('reason');
            $table->string('status')->default('PENDING'); // PENDING, PROCESSING, ACCEPTED, REJECTED, COMPLETED
            $table->float('old_score')->nullable();
            $table->float('new_score')->nullable();
            $table->text('response_note')->nullable();
            $table->foreignId('reviewed_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();
        });

        // 10. Nhật ký hệ thống / Audit log (Activity Logs)
        Schema::create('activity_logs', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->nullable()->constrained('users')->nullOnDelete();
            $table->string('action'); // login, logout, create_exam, approve_exam, publish_scores, lock_account, etc.
            $table->string('entity_type')->nullable(); // Exam, ExamSession, User, etc.
            $table->unsignedBigInteger('entity_id')->nullable();
            $table->text('description');
            $table->string('ip_address')->nullable();
            $table->json('details')->nullable();
            $table->timestamps();
        });

        // 11. Thông báo (Notifications)
        Schema::create('notifications', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained('users')->cascadeOnDelete();
            $table->string('title');
            $table->text('content');
            $table->string('type')->default('info'); // info, warning, success, alert
            $table->boolean('is_read')->default(false);
            $table->string('link')->nullable();
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     *
     * @return void
     */
    public function down()
    {
        Schema::dropIfExists('notifications');
        Schema::dropIfExists('activity_logs');
        Schema::dropIfExists('regrade_requests');
        Schema::dropIfExists('exam_violations');
        Schema::dropIfExists('exam_incidents');
        Schema::dropIfExists('invigilator_assignments');
        Schema::dropIfExists('exam_candidates');
        Schema::dropIfExists('exam_session_rooms');
        Schema::dropIfExists('exam_sessions');
        Schema::dropIfExists('exam_rooms');
        Schema::dropIfExists('examination_periods');
    }
};
