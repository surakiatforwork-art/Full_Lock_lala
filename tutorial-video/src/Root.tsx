import { Composition } from "remotion";
import { Tutorial } from "./Tutorial";
import timeline from "./timeline.json";
import { PhantomIntro } from './PhantomIntro';
import { DetailedWeb } from './DetailedWeb';
import detailedWeb from './detailed-web-timeline.json';
import { DetailedFloating } from './DetailedFloating';
import detailedFloating from './detailed-floating-timeline.json';
import {AppCourse} from './AppCourse';
import core from './complete-core-timeline.json';
import imported from './complete-import-timeline.json';

export const RemotionRoot: React.FC = () => {
  return (
    <>
      <Composition id="FullLockAppCore" component={()=><AppCourse group="core"/>} width={1080} height={1920} fps={30} durationInFrames={core.duration}/>
      <Composition id="FullLockAppImport" component={()=><AppCourse group="import"/>} width={1080} height={1920} fps={30} durationInFrames={imported.duration}/>
      <Composition id="FullLockFloatingGuide" component={DetailedFloating} width={1080} height={1920} fps={30} durationInFrames={detailedFloating.duration}/>
      <Composition id="FullLockDetailedWeb" component={DetailedWeb} width={1080} height={1920} fps={30} durationInFrames={detailedWeb.duration}/>
      <Composition id="PHANToMIntro" component={PhantomIntro} width={1080} height={1920} fps={30} durationInFrames={240}/>
      <Composition
        id="FullLockTutorialTH"
        component={Tutorial}
        width={1080}
        height={1920}
        fps={30}
        durationInFrames={timeline.duration}
      />
    </>
  );
};
