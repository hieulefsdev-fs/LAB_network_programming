<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class CheckRole
{
    /**
     * Handle an incoming request.
     *
     * @param  \Illuminate\Http\Request  $request
     * @param  \Closure(\Illuminate\Http\Request): (\Illuminate\Http\Response|\Illuminate\Http\RedirectResponse)  $next
     * @param  string[] ...$roles
     * @return \Illuminate\Http\Response|\Illuminate\Http\RedirectResponse
     */
    public function handle(Request $request, Closure $next, ...$roles)
    {
        if (! $request->user()) {
            return redirect()->route('login');
        }

        // Kiểm tra tài khoản có bị khóa không
        if ($request->user()->status === 'locked') {
            Auth::logout();
            $request->session()->invalidate();
            $request->session()->regenerateToken();
            return redirect()->route('login')->withErrors(['email' => 'Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Admin!']);
        }

        // Nếu không chỉ định roles thì cho qua
        if (empty($roles)) {
            return $next($request);
        }

        // Kiểm tra role
        if (! in_array($request->user()->role, $roles)) {
            if ($request->expectsJson()) {
                return response()->json(['message' => 'Bạn không có quyền truy cập chức năng này (403 Forbidden).'], 403);
            }
            abort(403, 'Bạn không có quyền truy cập vào chức năng hoặc khu vực này.');
        }

        return $next($request);
    }
}
