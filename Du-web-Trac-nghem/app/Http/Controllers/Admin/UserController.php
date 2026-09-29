<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\Faculty;
use App\Services\ActivityLogger;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;

class UserController extends Controller
{
    public function index(Request $request)
    {
        $query = User::with('faculty')->latest();

        // Lọc theo Role nếu có
        if ($request->filled('role')) {
            $query->where('role', $request->role);
        }

        // Lọc theo trạng thái
        if ($request->filled('status')) {
            $query->where('status', $request->status);
        }

        // Lọc theo khoa
        if ($request->filled('faculty_id')) {
            $query->where('faculty_id', $request->faculty_id);
        }

        // Tìm kiếm
        if ($request->filled('search')) {
            $query->where(function($q) use ($request) {
                $q->where('name', 'like', '%' . $request->search . '%')
                  ->orWhere('email', 'like', '%' . $request->search . '%')
                  ->orWhere('code', 'like', '%' . $request->search . '%');
            });
        }

        $users = $query->paginate(15)->withQueryString();
        $faculties = Faculty::all();

        return view('admin.users.index', compact('users', 'faculties'));
    }

    public function create()
    {
        $faculties = Faculty::all();
        $roles = [
            User::ROLE_ADMIN => 'Admin hệ thống',
            User::ROLE_TEACHER => 'Giảng viên',
            User::ROLE_MANAGER => 'Phòng Quản lý',
            User::ROLE_EXAMINATION => 'Phòng Khảo thí',
            User::ROLE_FACULTY => 'Khoa',
            User::ROLE_INVIGILATOR => 'Giám sát thi',
            User::ROLE_STUDENT => 'Sinh viên',
            User::ROLE_TRAINING => 'Phòng Đào tạo',
        ];
        return view('admin.users.create', compact('faculties', 'roles'));
    }

    public function store(Request $request)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'code' => 'nullable|string|max:50|unique:users,code',
            'email' => 'required|string|email|max:255|unique:users',
            'password' => 'required|string|min:6',
            'role' => 'required|in:admin,teacher,manager,examination,faculty,invigilator,student,training',
            'faculty_id' => 'nullable|exists:faculties,id',
            'phone' => 'nullable|string|max:20',
        ]);

        $user = User::create([
            'name' => $request->name,
            'code' => $request->code,
            'email' => $request->email,
            'password' => Hash::make($request->password),
            'role' => $request->role,
            'faculty_id' => $request->faculty_id,
            'phone' => $request->phone,
            'status' => 'active',
        ]);

        ActivityLogger::log('create_user', $user, "Admin tạo tài khoản {$user->email} với vai trò {$user->role_name}");

        return redirect()->route('users.index')->with('success', 'Đã tạo tài khoản thành công!');
    }

    public function edit(User $user)
    {
        $faculties = Faculty::all();
        $roles = [
            User::ROLE_ADMIN => 'Admin hệ thống',
            User::ROLE_TEACHER => 'Giảng viên',
            User::ROLE_MANAGER => 'Phòng Quản lý',
            User::ROLE_EXAMINATION => 'Phòng Khảo thí',
            User::ROLE_FACULTY => 'Khoa',
            User::ROLE_INVIGILATOR => 'Giám sát thi',
            User::ROLE_STUDENT => 'Sinh viên',
            User::ROLE_TRAINING => 'Phòng Đào tạo',
        ];
        return view('admin.users.edit', compact('user', 'faculties', 'roles'));
    }

    public function update(Request $request, User $user)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'code' => 'nullable|string|max:50|unique:users,code,' . $user->id,
            'email' => 'required|string|email|max:255|unique:users,email,' . $user->id,
            'role' => 'required|in:admin,teacher,manager,examination,faculty,invigilator,student,training',
            'faculty_id' => 'nullable|exists:faculties,id',
            'phone' => 'nullable|string|max:20',
            'password' => 'nullable|string|min:6',
        ]);

        $data = [
            'name' => $request->name,
            'code' => $request->code,
            'email' => $request->email,
            'role' => $request->role,
            'faculty_id' => $request->faculty_id,
            'phone' => $request->phone,
        ];

        if ($request->filled('password')) {
            $data['password'] = Hash::make($request->password);
        }

        $user->update($data);

        ActivityLogger::log('update_user', $user, "Admin cập nhật thông tin tài khoản {$user->email}");

        return redirect()->route('users.index')->with('success', 'Đã cập nhật tài khoản thành công!');
    }

    public function toggleStatus(User $user)
    {
        if ($user->id === auth()->id()) {
            return back()->with('error', 'Không thể tự khóa tài khoản của chính mình!');
        }

        $user->status = $user->status === 'active' ? 'locked' : 'active';
        $user->save();

        $actionText = $user->status === 'locked' ? 'Khóa' : 'Mở khóa';
        ActivityLogger::log('toggle_status_user', $user, "{$actionText} tài khoản {$user->email}");

        $message = $user->status === 'locked' ? 'Đã khóa tài khoản thành công!' : 'Đã mở khóa tài khoản!';
        return back()->with('success', $message);
    }

    public function resetPassword(Request $request, User $user)
    {
        $newPass = $request->password ?: 'password123';
        $user->password = Hash::make($newPass);
        $user->save();

        ActivityLogger::log('reset_password_user', $user, "Admin đặt lại mật khẩu cho tài khoản {$user->email}");

        return back()->with('success', "Đã đặt lại mật khẩu cho {$user->name}! Mật khẩu mới là: {$newPass}");
    }

    public function destroy(User $user)
    {
        if ($user->id === auth()->id()) {
            return back()->with('error', 'Không thể tự xóa tài khoản của chính mình!');
        }
        
        $email = $user->email;
        $user->delete();

        ActivityLogger::log('delete_user', null, "Xóa tài khoản {$email}");

        return back()->with('success', 'Đã xóa tài khoản!');
    }

    public function import(Request $request)
    {
        $request->validate([
            'file' => 'required|mimes:csv,txt'
        ]);

        $file = $request->file('file');
        $fileHandle = fopen($file->getPathname(), 'r');
        $header = fgetcsv($fileHandle);

        $count = 0;
        while (($row = fgetcsv($fileHandle)) !== false) {
            // Cột: 0: Tên, 1: Email, 2: Role, 3: MSSV/Code, 4: Password
            if (count($row) >= 3) {
                $email = trim($row[1]);
                if (!User::where('email', $email)->exists()) {
                    User::create([
                        'name' => trim($row[0]),
                        'email' => $email,
                        'role' => trim($row[2]) ?: 'student',
                        'code' => isset($row[3]) && $row[3] != '' ? trim($row[3]) : null,
                        'password' => Hash::make(isset($row[4]) && $row[4] != '' ? trim($row[4]) : 'password123'),
                        'status' => 'active'
                    ]);
                    $count++;
                }
            }
        }
        fclose($fileHandle);

        ActivityLogger::log('import_users', null, "Import thành công {$count} tài khoản từ CSV");

        return back()->with('success', "Đã import thành công $count tài khoản mới!");
    }
}
