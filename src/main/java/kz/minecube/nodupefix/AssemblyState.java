package kz.minecube.nodupefix;

// true пока Sable выполняет moveBlocks (сборка/разборка контрапшена).
// Флаг — boolean (не счётчик): при исключении внутри moveBlocks следующий
// успешный вызовы сбросит его в false, так что залипания нет.
public final class AssemblyState {
    public static boolean moving = false;
    private AssemblyState() {}
}
