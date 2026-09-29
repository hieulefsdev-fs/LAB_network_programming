<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\File;

class SystemController extends Controller
{
    public function index()
    {
        $backupDir = storage_path('app/backups');
        if (!File::exists($backupDir)) {
            File::makeDirectory($backupDir, 0755, true);
        }

        $files = File::files($backupDir);
        $backups = [];
        foreach ($files as $file) {
            $backups[] = [
                'name' => $file->getFilename(),
                'size' => round($file->getSize() / 1024, 2) . ' KB',
                'created_at' => date('d/m/Y H:i:s', $file->getMTime()),
                'path' => $file->getPathname(),
            ];
        }

        $systemInfo = [
            'php_version' => PHP_VERSION,
            'laravel_version' => app()->version(),
            'db_connection' => config('database.default'),
            'app_env' => config('app.env'),
            'app_debug' => config('app.debug') ? 'BẬT' : 'TẮT',
            'server_time' => now()->format('d/m/Y H:i:s'),
            'security_csrf' => 'Đã kích hoạt (VerifyCsrfToken)',
            'security_rate_limit' => 'Đã kích hoạt (throttle:api & auth)',
            'security_2fa_status' => 'Kiến trúc sẵn sàng (Sanctum/TOTP)',
        ];

        return view('admin.system.index', compact('backups', 'systemInfo'));
    }

    public function createBackup()
    {
        $backupDir = storage_path('app/backups');
        if (!File::exists($backupDir)) {
            File::makeDirectory($backupDir, 0755, true);
        }

        $sqliteFile = database_path('database.sqlite');
        $backupFileName = 'backup_' . date('Y_m_d_His') . '.sqlite';
        $destPath = $backupDir . '/' . $backupFileName;

        if (File::exists($sqliteFile)) {
            File::copy($sqliteFile, $destPath);
            ActivityLogger::log('create_backup', null, "Tạo bản sao lưu dữ liệu: {$backupFileName}");
            return back()->with('success', "Đã tạo bản sao lưu thành công: {$backupFileName}");
        }

        return back()->with('error', 'Không tìm thấy tệp cơ sở dữ liệu để sao lưu!');
    }
}
