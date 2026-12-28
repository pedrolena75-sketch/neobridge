package net.neoforged.neoforge.event.level;

import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.bus.api.ICancellableEvent;

/** Um bloco de notas tocou ou mudou de nota. A nota vanilla vai de 0 a 24: 12 por oitava, e so 24 e a oitava alta. */
public abstract class NoteBlockEvent extends BlockEvent {
   private int noteId;

   protected NoteBlockEvent(Level level, BlockPos pos, BlockState state, int note) {
      super(level, pos, state);
      this.noteId = note;
   }

   public NoteBlockEvent.Note getNote() {
      return NoteBlockEvent.Note.fromId(this.noteId);
   }

   public NoteBlockEvent.Octave getOctave() {
      return NoteBlockEvent.Octave.fromId(this.noteId);
   }

   public int getVanillaNoteId() {
      return this.noteId;
   }

   public void setNote(NoteBlockEvent.Note note, NoteBlockEvent.Octave octave) {
      Preconditions.checkArgument(octave != NoteBlockEvent.Octave.HIGH || note == NoteBlockEvent.Note.F_SHARP, "Na oitava alta so existe fa sustenido");
      this.noteId = note.ordinal() + octave.ordinal() * 12;
   }

   public static class Change extends NoteBlockEvent implements ICancellableEvent {
      private final NoteBlockEvent.Note oldNote;
      private final NoteBlockEvent.Octave oldOctave;

      public Change(Level level, BlockPos pos, BlockState state, int oldNote, int newNote) {
         super(level, pos, state, newNote);
         this.oldNote = NoteBlockEvent.Note.fromId(oldNote);
         this.oldOctave = NoteBlockEvent.Octave.fromId(oldNote);
      }

      public NoteBlockEvent.Note getOldNote() {
         return this.oldNote;
      }

      public NoteBlockEvent.Octave getOldOctave() {
         return this.oldOctave;
      }
   }

   public enum Note {
      F_SHARP, G, G_SHARP, A, A_SHARP, B, C, C_SHARP, D, D_SHARP, E, F;

      private static final NoteBlockEvent.Note[] values = values();

      static NoteBlockEvent.Note fromId(int id) {
         return values[id % 12];
      }
   }

   public enum Octave {
      LOW, MID, HIGH;

      static NoteBlockEvent.Octave fromId(int id) {
         return id < 12 ? LOW : id == 24 ? HIGH : MID;
      }
   }

   public static class Play extends NoteBlockEvent implements ICancellableEvent {
      private NoteBlockInstrument instrument;

      public Play(Level level, BlockPos pos, BlockState state, int note, NoteBlockInstrument instrument) {
         super(level, pos, state, note);
         this.instrument = instrument;
      }

      public NoteBlockInstrument getInstrument() {
         return this.instrument;
      }

      public void setInstrument(NoteBlockInstrument instrument) {
         this.instrument = instrument;
      }
   }
}
