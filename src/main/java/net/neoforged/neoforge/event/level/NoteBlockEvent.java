package net.neoforged.neoforge.event.level;

public abstract class NoteBlockEvent extends net.neoforged.neoforge.event.level.BlockEvent {
   private int noteId;
   protected NoteBlockEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, int p3) {
      super((net.minecraft.world.level.LevelAccessor)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
   }
   public net.neoforged.neoforge.event.level.NoteBlockEvent.Note getNote() {
      return (net.neoforged.neoforge.event.level.NoteBlockEvent.Note)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.NoteBlockEvent.Note.class, this, NoteBlockEvent.class, "net/neoforged/neoforge/event/level/NoteBlockEvent", "getNote");
   }
   public net.neoforged.neoforge.event.level.NoteBlockEvent.Octave getOctave() {
      return (net.neoforged.neoforge.event.level.NoteBlockEvent.Octave)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.NoteBlockEvent.Octave.class, this, NoteBlockEvent.class, "net/neoforged/neoforge/event/level/NoteBlockEvent", "getOctave");
   }
   public int getVanillaNoteId() {
      return 0;
   }
   public void setNote(net.neoforged.neoforge.event.level.NoteBlockEvent.Note p0, net.neoforged.neoforge.event.level.NoteBlockEvent.Octave p1) {
   }

   public static class Change extends net.neoforged.neoforge.event.level.NoteBlockEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.neoforged.neoforge.event.level.NoteBlockEvent.Note oldNote;
      private net.neoforged.neoforge.event.level.NoteBlockEvent.Octave oldOctave;
      public Change(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, int p3, int p4) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null, 0);
         this.oldNote = null;
         this.oldOctave = null;
      }
      public net.neoforged.neoforge.event.level.NoteBlockEvent.Note getOldNote() {
         return this.oldNote;
      }
      public net.neoforged.neoforge.event.level.NoteBlockEvent.Octave getOldOctave() {
         return this.oldOctave;
      }
   }

   public enum Note {
      F_SHARP, G, G_SHARP, A, A_SHARP, B, C, C_SHARP, D, D_SHARP, E, F;
      private static final net.neoforged.neoforge.event.level.NoteBlockEvent.Note[] values = null;
      private Note() {
      }
      static net.neoforged.neoforge.event.level.NoteBlockEvent.Note fromId(int p0) {
         return (net.neoforged.neoforge.event.level.NoteBlockEvent.Note)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.NoteBlockEvent.Note.class, null, NoteBlockEvent.Note.class, "net/neoforged/neoforge/event/level/NoteBlockEvent$Note", "fromId");
      }
   }

   public enum Octave {
      LOW, MID, HIGH;
      private Octave() {
      }
      static net.neoforged.neoforge.event.level.NoteBlockEvent.Octave fromId(int p0) {
         return (net.neoforged.neoforge.event.level.NoteBlockEvent.Octave)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.NoteBlockEvent.Octave.class, null, NoteBlockEvent.Octave.class, "net/neoforged/neoforge/event/level/NoteBlockEvent$Octave", "fromId");
      }
   }

   public static class Play extends net.neoforged.neoforge.event.level.NoteBlockEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.minecraft.world.level.block.state.properties.NoteBlockInstrument instrument;
      public Play(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, int p3, net.minecraft.world.level.block.state.properties.NoteBlockInstrument p4) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null, 0);
      }
      public net.minecraft.world.level.block.state.properties.NoteBlockInstrument getInstrument() {
         return this.instrument;
      }
      public void setInstrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument p0) {
         this.instrument = p0;
      }
   }
}
